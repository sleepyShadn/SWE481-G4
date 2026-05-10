

--  for trigram indexes used by contains search: %keyword%
CREATE EXTENSION IF NOT EXISTS pg_trgm;

-- Default list with title sorting
CREATE INDEX IF NOT EXISTS idx_movies_title_id
ON movies (title, id);

-- Browse by title character
CREATE INDEX IF NOT EXISTS idx_movies_lower_title_pattern
ON movies (lower(title) text_pattern_ops);

-- Search by title contains keyword
CREATE INDEX IF NOT EXISTS idx_movies_lower_title_trgm
ON movies USING gin (lower(title) gin_trgm_ops);

-- Search by director contains keyword
CREATE INDEX IF NOT EXISTS idx_movies_lower_director_trgm
ON movies USING gin (lower(director) gin_trgm_ops);

-- Exact year filter
CREATE INDEX IF NOT EXISTS idx_movies_year
ON movies (year);

-- Search by star name contains keyword
CREATE INDEX IF NOT EXISTS idx_stars_lower_name_trgm
ON stars USING gin (lower(name) gin_trgm_ops);

-- when loading genres for each movie
CREATE INDEX IF NOT EXISTS idx_genres_in_movies_movieid
ON genres_in_movies (movieid);

--  when loading stars for each movie
CREATE INDEX IF NOT EXISTS idx_stars_in_movies_movieid
ON stars_in_movies (movieid);

-- Rating sorting
CREATE INDEX IF NOT EXISTS idx_ratings_rating_movieid
ON ratings (rating DESC, movieid);