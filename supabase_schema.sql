-- Supabase SQL Schema & Initial Seed Data for Artopia App

-- 1. Profiles Table
CREATE TABLE IF NOT EXISTS public.profiles (
    id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    full_name TEXT NOT NULL,
    email TEXT NOT NULL,
    avatar_url TEXT,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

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
    current_bid DOUBLE PRECISION DEFAULT 0.0,
    estimated_min DOUBLE PRECISION DEFAULT 0.0,
    estimated_max DOUBLE PRECISION DEFAULT 0.0,
    remaining_seconds INT DEFAULT 3045,
    is_live BOOLEAN DEFAULT TRUE,
    image_url TEXT,
    badge TEXT,
    dimensions TEXT DEFAULT '120 × 90 cm',
    ships_from TEXT DEFAULT 'Madrid',
    category_id TEXT REFERENCES public.categories(id) ON DELETE SET NULL,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 4. Bids Table
CREATE TABLE IF NOT EXISTS public.bids (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    auction_id TEXT NOT NULL REFERENCES public.auctions(id) ON DELETE CASCADE,
    user_id UUID REFERENCES public.profiles(id) ON DELETE SET NULL,
    user_name TEXT NOT NULL,
    amount DOUBLE PRECISION NOT NULL,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 5. Favorites Table
CREATE TABLE IF NOT EXISTS public.favorites (
    user_id UUID NOT NULL REFERENCES public.profiles(id) ON DELETE CASCADE,
    auction_id TEXT NOT NULL REFERENCES public.auctions(id) ON DELETE CASCADE,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    PRIMARY KEY (user_id, auction_id)
);

-- Row Level Security (RLS)
ALTER TABLE public.profiles ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.categories ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.auctions ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.bids ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.favorites ENABLE ROW LEVEL SECURITY;

-- Security Policies
CREATE POLICY "Public Read Categories" ON public.categories FOR SELECT USING (true);
CREATE POLICY "Public Read Auctions" ON public.auctions FOR SELECT USING (true);
CREATE POLICY "Public Read Bids" ON public.bids FOR SELECT USING (true);
CREATE POLICY "Public Read Profiles" ON public.profiles FOR SELECT USING (true);
CREATE POLICY "Users manage own profile" ON public.profiles FOR ALL USING (auth.uid() = id);
CREATE POLICY "Public Insert Bids" ON public.bids FOR INSERT WITH CHECK (true);
CREATE POLICY "Users manage favorites" ON public.favorites FOR ALL USING (auth.uid() = user_id);

-- Initial Seed Data
INSERT INTO public.categories (id, name, display_order) VALUES
('paintings', 'Paintings', 1),
('sculptures', 'Sculptures', 2),
('digital_art', 'Digital Art', 3),
('crafts', 'Crafts', 4),
('photography', 'Photography', 5)
ON CONFLICT (id) DO NOTHING;

INSERT INTO public.auctions (id, title, artist, year, medium, current_bid, estimated_min, estimated_max, remaining_seconds, is_live, category_id) VALUES
('golden-tide', 'Golden Tide', 'Elena Marquez', '2025', 'Original 1/1 Oil on Linen', 700.0, 800.0, 1200.0, 3045, true, 'paintings'),
('bold-gaze', 'Bold Gaze', 'Elena Rostova', '2024', 'Oil on Canvas', 1850.0, 1500.0, 2200.0, 8100, true, 'paintings'),
('dreamscape-harmony', 'Dreamscape Harmony', 'Arif Rahiman', '2025', 'Stained Glass & Canvas', 1200.0, 1000.0, 1500.0, 19920, true, 'digital_art'),
('mona-grace', 'Mona Grace', 'Leetiarde', '2023', 'Renaissance Oil Replica', 950.0, 800.0, 1300.0, 29400, false, 'paintings')
ON CONFLICT (id) DO NOTHING;

INSERT INTO public.bids (auction_id, user_name, amount) VALUES
('golden-tide', 'Carla Wildner', 690.0),
('golden-tide', 'Carmen Beltran', 600.0),
('golden-tide', 'Jason Anderson', 560.0),
('golden-tide', 'Olivia Martinez', 520.0);
