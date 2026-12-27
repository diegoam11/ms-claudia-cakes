-- ============================================================================
-- Sample seed data for local development only (do not run in production)
-- ============================================================================

INSERT INTO categories (name, display_name) VALUES
    ('Cumpleaños', 'Cumpleaños 🎂'),
    ('Cupcakes', 'Cupcakes 🧁'),
    ('Infantil', 'Infantil 🎈'),
    ('Bodas', 'Bodas 💍')
ON CONFLICT (name) DO NOTHING;

INSERT INTO cakes (name, published_at, image_key, display_order) VALUES
    ('Torta Floral Vintage', NOW() - INTERVAL '10 days', 'cakes/torta-floral-vintage.webp', 1.0),
    ('Torta Temática Dinosaurios', NOW() - INTERVAL '8 days', 'cakes/torta-dinosaurios.webp', 2.0),
    ('Caja de 12 Cupcakes Personalizados', NOW() - INTERVAL '5 days', 'cakes/cupcakes-personalizados.webp', 3.0),
    ('Torta de Boda Minimalista', NOW() - INTERVAL '2 days', 'cakes/torta-boda-minimalista.webp', NULL);

INSERT INTO cake_categories (cake_id, category_id)
SELECT ck.id, ct.id
FROM cakes ck
JOIN categories ct ON (
    (ck.name = 'Torta Floral Vintage' AND ct.name = 'Cumpleaños') OR
    (ck.name = 'Torta Temática Dinosaurios' AND ct.name IN ('Cumpleaños', 'Infantil')) OR
    (ck.name = 'Caja de 12 Cupcakes Personalizados' AND ct.name IN ('Cupcakes', 'Cumpleaños')) OR
    (ck.name = 'Torta de Boda Minimalista' AND ct.name = 'Bodas')
)
ON CONFLICT DO NOTHING;
