-- Roda depois do Hibernate, a cada subida; precisa ser idempotente
create extension if not exists unaccent;
alter table posts add column if not exists search_vector tsvector;
create index if not exists idx_posts_search_vector on posts using gin (search_vector);
