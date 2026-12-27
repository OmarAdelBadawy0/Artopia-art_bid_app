-- Supabase Complete Production SQL Schema, Trigger, RPC & RLS Policies for Artopia App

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

-- 3. Auctions Table
CREATE TABLE IF NOT EXISTS public.auctions (
    id TEXT PRIMARY KEY,
    title TEXT NOT NULL,
    artist TEXT NOT NULL,
    year TEXT,
    medium TEXT,
    current_bid NUMERIC(12,2) DEFAULT 0.0,
    estimated_min NUMERIC(12,2) DEFAULT 0.0,
    estimated_max NUMERIC(12,2) DEFAULT 0.0,
    remaining_seconds INT DEFAULT 3045,
    ends_at TIMESTAMPTZ DEFAULT (NOW() + INTERVAL '1 day'),
    is_live BOOLEAN DEFAULT TRUE,
    image_url TEXT,
    badge TEXT,
    dimensions TEXT,
    ships_from TEXT,
    category_id TEXT REFERENCES public.categories(id) ON DELETE SET NULL,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 4. Bids Table
CREATE TABLE IF NOT EXISTS public.bids (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    auction_id TEXT NOT NULL REFERENCES public.auctions(id) ON DELETE CASCADE,
    user_id UUID REFERENCES public.profiles(id) ON DELETE SET NULL,
    user_name TEXT NOT NULL,
    amount NUMERIC(12,2) NOT NULL,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 5. Favorites Table
CREATE TABLE IF NOT EXISTS public.favorites (
    user_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    auction_id TEXT NOT NULL REFERENCES public.auctions(id) ON DELETE CASCADE,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    PRIMARY KEY (user_id, auction_id)
);

-- 6. Orders Table (Paid Artworks)
CREATE TABLE IF NOT EXISTS public.orders (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    auction_id TEXT REFERENCES public.auctions(id) ON DELETE SET NULL,
    title TEXT NOT NULL,
    price NUMERIC(12,2) NOT NULL,
    image_url TEXT,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 7. Creations Table (Artist Studio Creations)
CREATE TABLE IF NOT EXISTS public.creations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    title TEXT NOT NULL,
    price NUMERIC(12,2) NOT NULL,
    status TEXT NOT NULL DEFAULT 'PUBLISHED',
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
    v_is_live BOOLEAN;
    v_ends_at TIMESTAMPTZ;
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
    SELECT current_bid, is_live, ends_at INTO v_current_bid, v_is_live, v_ends_at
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

    -- Insert bid record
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

-- Database Indexes for Query Optimization
CREATE INDEX IF NOT EXISTS idx_auctions_is_live ON public.auctions(is_live);
CREATE INDEX IF NOT EXISTS idx_auctions_category_id ON public.auctions(category_id);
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

-- Clean Up Old Insecure Policies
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
