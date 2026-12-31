-- Supabase Complete Production SQL Schema, Trigger, RPC, Storage & RLS Policies for Artopia App

-- 1. Profiles Table
CREATE TABLE IF NOT EXISTS public.profiles (
    id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    full_name TEXT NOT NULL,
    email TEXT NOT NULL,
    handle TEXT,
    bio TEXT,
    avatar_url TEXT,
    is_verified BOOLEAN DEFAULT FALSE,
    artworks_count INT DEFAULT 0,
    followers_count INT DEFAULT 0,
    bids_count INT DEFAULT 0,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- Automatic Profile Creation Trigger on User Sign Up
CREATE OR REPLACE FUNCTION public.handle_new_user()
RETURNS TRIGGER AS $$
BEGIN
    INSERT INTO public.profiles (id, full_name, email, handle)
    VALUES (
        NEW.id,
        COALESCE(NEW.raw_user_meta_data->>'full_name', SPLIT_PART(NEW.email, '@', 1)),
        NEW.email,
        '@' || LOWER(SPLIT_PART(NEW.email, '@', 1))
    )
    ON CONFLICT (id) DO UPDATE
    SET full_name = EXCLUDED.full_name,
        email = EXCLUDED.email;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

DROP TRIGGER IF EXISTS on_auth_user_created ON auth.users;
CREATE TRIGGER on_auth_user_created
    AFTER INSERT ON auth.users
    FOR EACH ROW EXECUTE FUNCTION public.handle_new_user();

-- 2. Categories Table
CREATE TABLE IF NOT EXISTS public.categories (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    image_url TEXT,
    display_order INT DEFAULT 0
);

-- 3. Creations Table (Artist Studio Creations / Artwork Information)
CREATE TABLE IF NOT EXISTS public.creations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    title TEXT NOT NULL,
    description TEXT,
    price NUMERIC(12,2) NOT NULL,
    medium TEXT,
    year TEXT,
    dimensions TEXT,
    category_id TEXT REFERENCES public.categories(id) ON DELETE SET NULL,
    status TEXT NOT NULL DEFAULT 'IN_REVIEW',
    image_url TEXT,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

-- Force Initial Creation Status to 'IN_REVIEW' on New Uploads
CREATE OR REPLACE FUNCTION public.set_initial_creation_status()
RETURNS TRIGGER AS $$
BEGIN
    NEW.status := 'IN_REVIEW';
    RETURN NEW;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

DROP TRIGGER IF EXISTS enforce_initial_creation_status ON public.creations;
CREATE TRIGGER enforce_initial_creation_status
    BEFORE INSERT ON public.creations
    FOR EACH ROW EXECUTE FUNCTION public.set_initial_creation_status();

-- 4. Auctions Table (Auction Event linked to a Creation)
CREATE TABLE IF NOT EXISTS public.auctions (
    id TEXT PRIMARY KEY DEFAULT gen_random_uuid()::text,
    creation_id UUID REFERENCES public.creations(id) ON DELETE SET NULL,
    starting_price NUMERIC(12,2) DEFAULT 0.0,
    current_bid NUMERIC(12,2) DEFAULT 0.0,
    estimated_min NUMERIC(12,2) DEFAULT 0.0,
    estimated_max NUMERIC(12,2) DEFAULT 0.0,
    remaining_seconds INT DEFAULT 3045,
    ends_at TIMESTAMPTZ DEFAULT (NOW() + INTERVAL '1 day'),
    is_live BOOLEAN DEFAULT TRUE,
    -- Legacy fallback fields for backward compatibility
    title TEXT,
    artist TEXT,
    year TEXT,
    medium TEXT,
    image_url TEXT,
    badge TEXT,
    dimensions TEXT,
    ships_from TEXT,
    category_id TEXT REFERENCES public.categories(id) ON DELETE SET NULL,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- Database Unique Constraint: Enforce ONE Auction Per Creation Lifetime
CREATE UNIQUE INDEX IF NOT EXISTS idx_auctions_unique_creation_id
ON public.auctions(creation_id)
WHERE creation_id IS NOT NULL;

-- 5. Bids Table
CREATE TABLE IF NOT EXISTS public.bids (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    auction_id TEXT NOT NULL REFERENCES public.auctions(id) ON DELETE CASCADE,
    user_id UUID REFERENCES public.profiles(id) ON DELETE SET NULL,
    user_name TEXT NOT NULL,
    amount NUMERIC(12,2) NOT NULL,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 6. Favorites Table
CREATE TABLE IF NOT EXISTS public.favorites (
    user_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    auction_id TEXT NOT NULL REFERENCES public.auctions(id) ON DELETE CASCADE,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    PRIMARY KEY (user_id, auction_id)
);

-- 7. Orders Table (Paid Artworks)
CREATE TABLE IF NOT EXISTS public.orders (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    auction_id TEXT REFERENCES public.auctions(id) ON DELETE SET NULL,
    title TEXT NOT NULL,
    price NUMERIC(12,2) NOT NULL,
    image_url TEXT,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- Atomic Server-Side Bid Placement RPC Function
CREATE OR REPLACE FUNCTION public.place_bid(
    p_auction_id TEXT,
    p_amount NUMERIC
)
RETURNS JSONB AS $$
DECLARE
    v_user_id UUID;
    v_user_name TEXT;
    v_current_bid NUMERIC;
    v_estimated_max NUMERIC;
    v_is_live BOOLEAN;
    v_ends_at TIMESTAMPTZ;
    v_title TEXT;
    v_image_url TEXT;
BEGIN
    v_user_id := auth.uid();
    IF v_user_id IS NULL THEN
        RAISE EXCEPTION 'User must be authenticated to place a bid';
    END IF;

    -- Fetch user display name
    SELECT full_name INTO v_user_name FROM public.profiles WHERE id = v_user_id;
    IF v_user_name IS NULL THEN
        v_user_name := 'Anonymous Bidder';
    END IF;

    -- Lock auction row for update to prevent race conditions
    SELECT current_bid, estimated_max, is_live, ends_at, title, image_url
    INTO v_current_bid, v_estimated_max, v_is_live, v_ends_at, v_title, v_image_url
    FROM public.auctions
    WHERE id = p_auction_id
    FOR UPDATE;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Auction % not found', p_auction_id;
    END IF;

    IF NOT v_is_live THEN
        RAISE EXCEPTION 'Auction is no longer live';
    END IF;

    IF v_ends_at IS NOT NULL AND v_ends_at < NOW() THEN
        RAISE EXCEPTION 'Auction has expired';
    END IF;

    IF p_amount <= v_current_bid THEN
        RAISE EXCEPTION 'Bid amount must be higher than current bid of %', v_current_bid;
    END IF;

    -- If bid reaches or exceeds Buy Now (estimated_max), close auction and generate sale
    IF v_estimated_max > 0 AND p_amount >= v_estimated_max THEN
        INSERT INTO public.bids (auction_id, user_id, user_name, amount)
        VALUES (p_auction_id, v_user_id, v_user_name, v_estimated_max);

        UPDATE public.auctions
        SET current_bid = v_estimated_max, is_live = false
        WHERE id = p_auction_id;

        INSERT INTO public.orders (user_id, auction_id, title, price, image_url)
        VALUES (v_user_id, p_auction_id, COALESCE(v_title, 'Artwork'), v_estimated_max, v_image_url);

        RETURN jsonb_build_object(
            'success', true,
            'auction_id', p_auction_id,
            'current_bid', v_estimated_max,
            'status', 'SOLD',
            'buy_now_triggered', true
        );
    END IF;

    -- Insert standard bid record
    INSERT INTO public.bids (auction_id, user_id, user_name, amount)
    VALUES (p_auction_id, v_user_id, v_user_name, p_amount);

    -- Update auction current bid
    UPDATE public.auctions
    SET current_bid = p_amount
    WHERE id = p_auction_id;

    RETURN jsonb_build_object(
        'success', true,
        'auction_id', p_auction_id,
        'current_bid', p_amount
    );
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

-- Server-Side RPC: Buy Now Instant Purchase
CREATE OR REPLACE FUNCTION public.buy_now(
    p_auction_id TEXT
)
RETURNS JSONB AS $$
DECLARE
    v_user_id UUID := auth.uid();
    v_user_name TEXT;
    v_buy_now_price NUMERIC;
    v_is_live BOOLEAN;
    v_ends_at TIMESTAMPTZ;
    v_title TEXT;
    v_image_url TEXT;
BEGIN
    IF v_user_id IS NULL THEN
        RAISE EXCEPTION 'User must be authenticated to purchase artwork';
    END IF;

    SELECT full_name INTO v_user_name FROM public.profiles WHERE id = v_user_id;

    SELECT estimated_max, is_live, ends_at, title, image_url
    INTO v_buy_now_price, v_is_live, v_ends_at, v_title, v_image_url
    FROM public.auctions
    WHERE id = p_auction_id
    FOR UPDATE;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Auction % not found', p_auction_id;
    END IF;

    IF NOT v_is_live OR (v_ends_at IS NOT NULL AND v_ends_at < NOW()) THEN
        RAISE EXCEPTION 'Auction is no longer active';
    END IF;

    IF v_buy_now_price IS NULL OR v_buy_now_price <= 0 THEN
        RAISE EXCEPTION 'Buy Now is not available for this auction';
    END IF;

    -- Update auction state to SOLD and end live status
    UPDATE public.auctions
    SET current_bid = v_buy_now_price,
        is_live = false
    WHERE id = p_auction_id;

    -- Create order record
    INSERT INTO public.orders (user_id, auction_id, title, price, image_url)
    VALUES (v_user_id, p_auction_id, COALESCE(v_title, 'Artwork'), v_buy_now_price, v_image_url);

    RETURN jsonb_build_object(
        'success', true,
        'auction_id', p_auction_id,
        'price', v_buy_now_price,
        'status', 'SOLD'
    );
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

-- Server-Side RPC: Create Auction from Creation
CREATE OR REPLACE FUNCTION public.create_auction_from_creation(
    p_creation_id UUID,
    p_starting_price NUMERIC,
    p_estimated_min NUMERIC,
    p_estimated_max NUMERIC,
    p_ends_at TIMESTAMPTZ
)
RETURNS JSONB AS $$
DECLARE
    v_user_id UUID := auth.uid();
    v_creation_title TEXT;
    v_creation_image TEXT;
    v_creation_medium TEXT;
    v_creation_year TEXT;
    v_creation_category TEXT;
    v_artist_name TEXT;
    v_auction_id TEXT;
BEGIN
    IF v_user_id IS NULL THEN
        RAISE EXCEPTION 'User must be authenticated to create an auction';
    END IF;

    -- Check if ANY auction already exists for this creation_id
    IF EXISTS (SELECT 1 FROM public.auctions WHERE creation_id = p_creation_id) THEN
        RAISE EXCEPTION 'An auction already exists for this creation. A creation can only be auctioned once in its lifetime.';
    END IF;

    -- Verify creation ownership
    SELECT title, image_url, medium, year, category_id INTO v_creation_title, v_creation_image, v_creation_medium, v_creation_year, v_creation_category
    FROM public.creations
    WHERE id = p_creation_id AND user_id = v_user_id;

    IF v_creation_title IS NULL THEN
        RAISE EXCEPTION 'Creation % not found or does not belong to user', p_creation_id;
    END IF;

    -- Fetch artist profile name
    SELECT full_name INTO v_artist_name FROM public.profiles WHERE id = v_user_id;

    v_auction_id := gen_random_uuid()::text;

    -- Insert new auction row linked to creation_id
    INSERT INTO public.auctions (
        id, creation_id, starting_price, current_bid, estimated_min, estimated_max,
        ends_at, is_live, title, artist, year, medium, image_url, category_id
    ) VALUES (
        v_auction_id, p_creation_id, p_starting_price, p_starting_price, p_estimated_min, p_estimated_max,
        p_ends_at, true, v_creation_title, COALESCE(v_artist_name, 'Artist'), v_creation_year, v_creation_medium, v_creation_image, v_creation_category
    );

    RETURN jsonb_build_object(
        'success', true,
        'auction_id', v_auction_id,
        'creation_id', p_creation_id
    );
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

-- Database Indexes for Query Optimization
CREATE INDEX IF NOT EXISTS idx_auctions_is_live ON public.auctions(is_live);
CREATE INDEX IF NOT EXISTS idx_auctions_category_id ON public.auctions(category_id);
CREATE INDEX IF NOT EXISTS idx_auctions_creation_id ON public.auctions(creation_id);
CREATE INDEX IF NOT EXISTS idx_bids_auction_id_created ON public.bids(auction_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_favorites_user_id ON public.favorites(user_id);
CREATE INDEX IF NOT EXISTS idx_orders_user_id ON public.orders(user_id);
CREATE INDEX IF NOT EXISTS idx_creations_user_id ON public.creations(user_id);

-- Row Level Security (RLS) Enablement
ALTER TABLE public.profiles ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.categories ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.auctions ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.bids ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.favorites ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.orders ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.creations ENABLE ROW LEVEL SECURITY;

-- Clean Up Old Policies
DROP POLICY IF EXISTS "Public Read Categories" ON public.categories;
DROP POLICY IF EXISTS "Public Read Auctions" ON public.auctions;
DROP POLICY IF EXISTS "Public Read Bids" ON public.bids;
DROP POLICY IF EXISTS "Public Read Profiles" ON public.profiles;
DROP POLICY IF EXISTS "Public Read Orders" ON public.orders;
DROP POLICY IF EXISTS "Public Read Creations" ON public.creations;
DROP POLICY IF EXISTS "Users manage own profile" ON public.profiles;
DROP POLICY IF EXISTS "Public Insert Bids" ON public.bids;
DROP POLICY IF EXISTS "Users manage favorites" ON public.favorites;

-- Secure RLS Policies
CREATE POLICY "Public Read Categories" ON public.categories FOR SELECT USING (true);
CREATE POLICY "Public Read Auctions" ON public.auctions FOR SELECT USING (true);
CREATE POLICY "Public Read Bids" ON public.bids FOR SELECT USING (true);
CREATE POLICY "Public Read Profiles" ON public.profiles FOR SELECT USING (true);
CREATE POLICY "Users Update Own Profile" ON public.profiles FOR UPDATE USING (auth.uid() = id);

CREATE POLICY "Users Read Own Favorites" ON public.favorites FOR SELECT USING (auth.uid() = user_id);
CREATE POLICY "Users Insert Own Favorites" ON public.favorites FOR INSERT WITH CHECK (auth.uid() = user_id);
CREATE POLICY "Users Delete Own Favorites" ON public.favorites FOR DELETE USING (auth.uid() = user_id);

CREATE POLICY "Users Read Own Orders" ON public.orders FOR SELECT USING (auth.uid() = user_id);
CREATE POLICY "Users Read Own Creations" ON public.creations FOR SELECT USING (auth.uid() = user_id OR status = 'PUBLISHED');
CREATE POLICY "Users Manage Own Creations" ON public.creations FOR ALL USING (auth.uid() = user_id);

-- Supabase Storage Bucket & RLS Policies for Artworks
INSERT INTO storage.buckets (id, name, public)
VALUES ('artworks', 'artworks', true)
ON CONFLICT (id) DO NOTHING;

DROP POLICY IF EXISTS "Public Read Artwork Images" ON storage.objects;
DROP POLICY IF EXISTS "Users Upload Own Artwork Images" ON storage.objects;
DROP POLICY IF EXISTS "Users Delete Own Artwork Images" ON storage.objects;

CREATE POLICY "Public Read Artwork Images" ON storage.objects FOR SELECT USING (bucket_id = 'artworks');
CREATE POLICY "Users Upload Own Artwork Images" ON storage.objects FOR INSERT WITH CHECK (
    bucket_id = 'artworks' AND auth.uid()::text = (storage.foldername(name))[1]
);
CREATE POLICY "Users Delete Own Artwork Images" ON storage.objects FOR DELETE USING (
    bucket_id = 'artworks' AND auth.uid()::text = (storage.foldername(name))[1]
);

-- Initial Seed Data
INSERT INTO public.categories (id, name, display_order) VALUES
('paintings', 'Paintings', 1),
('sculptures', 'Sculptures', 2),
('digital_art', 'Digital Art', 3),
('crafts', 'Crafts', 4),
('photography', 'Photography', 5)
ON CONFLICT (id) DO NOTHING;

INSERT INTO public.auctions (id, title, artist, year, medium, current_bid, estimated_min, estimated_max, remaining_seconds, ends_at, is_live, category_id) VALUES
('golden-tide', 'Golden Tide', 'Elena Marquez', '2025', 'Original 1/1 Oil on Linen', 700.00, 800.00, 1200.00, 3045, (NOW() + INTERVAL '1 day'), true, 'paintings'),
('bold-gaze', 'Bold Gaze', 'Elena Rostova', '2024', 'Oil on Canvas', 2850.00, 1500.00, 3200.00, 765, (NOW() + INTERVAL '2 hours'), true, 'paintings'),
('abstract-flow', 'Abstract Flow', 'Marcus Hale', '2025', 'Acrylic & Glass', 1200.00, 1000.00, 1800.00, 5057, (NOW() + INTERVAL '5 hours'), true, 'digital_art'),
('ancient-beauty', 'Ancient Beauty', 'Sofia Dimitriou', '2023', 'Marble Sculpture Replica', 3200.00, 2500.00, 4000.00, 8250, (NOW() + INTERVAL '8 hours'), true, 'sculptures'),
('mona-grace', 'Mona Grace', 'Leetiarde', '2023', 'Renaissance Oil Replica', 950.00, 800.00, 1300.00, 0, (NOW() - INTERVAL '1 hour'), false, 'paintings')
ON CONFLICT (id) DO NOTHING;
