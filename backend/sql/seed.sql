-- Datos semilla de demostración para Puno (Illari)
-- Contraseña de las cuentas de prueba: Illari123!

INSERT INTO usuarios (id, nombre, email, password_hash, rol) VALUES
    (1, 'Viajero Demo', 'viajero@illary.pe', '$2b$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/X4.e6.y3Q7Q8W6Z3W', 'usuario'),
    (2, 'Negocio Demo', 'negocio@illary.pe', '$2b$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/X4.e6.y3Q7Q8W6Z3W', 'negocio'),
    (3, 'Admin Illari', 'admin@illary.pe', '$2b$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/X4.e6.y3Q7Q8W6Z3W', 'admin')
ON CONFLICT (email) DO NOTHING;

INSERT INTO categorias (id, nombre, tipo) VALUES
    (1, 'Cultura e Historia', 'atractivo'),
    (2, 'Naturaleza y Lago', 'atractivo'),
    (3, 'Miradores', 'atractivo'),
    (4, 'Gastronomía Puneña', 'restaurante'),
    (5, 'Hospedaje', 'hospedaje'),
    (6, 'Transporte Lacustre', 'transporte'),
    (7, 'Artesanía y Servicios', 'servicio')
ON CONFLICT (id) DO NOTHING;

INSERT INTO lugares (id, tipo, nombre, descripcion, categoria_id, lat, lng, direccion, horario, contacto, imagen_url, estado, dueno_id, es_muestra) VALUES
    (1, 'atractivo', 'Islas Flotantes de los Uros', 'Conjunto de islas artificiales construidas con totora sobre el Lago Titicaca.', 2, -15.8194, -69.9722, 'Bahía de Puno, Lago Titicaca', '07:00 - 17:00', '', '/static/lugares/lugar_1.jpg', 'publicado', NULL, TRUE),
    (2, 'atractivo', 'Plaza Mayor de Puno', 'Corazón histórico de la ciudad frente a la Basílica Catedral.', 1, -15.8402, -70.0280, 'Jr. Lima con Jr. Deustua, Puno', '24 horas', '', '/static/lugares/lugar_2.jpg', 'publicado', NULL, TRUE),
    (3, 'atractivo', 'Mirador Kuntur Wasi', 'Mirador panorámico con escultura del cóndor andino y vista al lago.', 3, -15.8456, -70.0329, 'Cerro Kuntur Wasi, Puno', '06:00 - 19:00', '', '/static/lugares/lugar_3.jpg', 'publicado', NULL, TRUE),
    (4, 'atractivo', 'Mirador Puma Uta', 'Mirador norte con vista amplia a la bahía interior de Puno.', 3, -15.8260, -70.0218, 'Alto Puno, Puno', '06:00 - 19:00', '', '/static/lugares/lugar_4.jpg', 'publicado', NULL, TRUE),
    (5, 'atractivo', 'Complejo Arqueológico de Sillustani', 'Chullpas funerarias preincas e incas junto a la laguna Umayo.', 1, -15.7214, -70.1583, 'Península de Umayo, Puno', '08:30 - 17:00', '', '/static/lugares/lugar_5.jpg', 'publicado', NULL, TRUE),
    (6, 'atractivo', 'Isla Taquile', 'Isla reconocida por su arte textil tradicional y paisajes del Titicaca.', 2, -15.7717, -69.6836, 'Lago Titicaca, Puno', '07:00 - 16:30', '', '/static/lugares/lugar_6.jpg', 'publicado', NULL, TRUE),
    (7, 'atractivo', 'Parque Pino', 'Tradicional plazuela céntrica punto de encuentro cultural y peatonal.', 1, -15.8380, -70.0265, 'Jr. Lima cdra. 2, Puno', '24 horas', '', '/static/lugares/lugar_7.jpg', 'publicado', NULL, TRUE),
    (8, 'atractivo', 'Arco Deustua', 'Monumento histórico de piedra construido en memoria de la independencia.', 1, -15.8355, -70.0273, 'Jr. Independencia, Puno', '24 horas', '', '/static/lugares/lugar_8.jpg', 'publicado', NULL, TRUE),
    (9, 'restaurante', 'La Choza de Oscar (Muestra)', 'Cocina regional con trucha del Titicaca, quinua y chairo puneño.', 4, -15.8391, -70.0272, 'Jr. Lima 432, Puno', '11:30 - 22:00', '+51 951 000 101', '/static/lugares/lugar_9.jpg', 'publicado', 2, TRUE),
    (10, 'restaurante', 'Sabores del Lago (Muestra)', 'Platos típicos andinos y cafés calientes para el frío altiplánico.', 4, -15.8412, -70.0259, 'Jr. Puno 215, Puno', '08:00 - 21:30', '+51 951 000 102', '/static/lugares/lugar_10.jpg', 'publicado', 2, TRUE),
    (11, 'hospedaje', 'Posada Amanecer Titicaca (Muestra)', 'Alojamiento acogedor cercano al puerto y zona céntrica.', 5, -15.8374, -70.0195, 'Av. Titicaca 180, Puno', '24 horas', '+51 951 000 103', '/static/lugares/lugar_11.jpg', 'publicado', 2, TRUE),
    (12, 'hospedaje', 'Hostal Kuntur (Muestra)', 'Habitaciones calefaccionadas con desayuno andino incluido.', 5, -15.8407, -70.0294, 'Jr. Arequipa 310, Puno', '24 horas', '+51 951 000 104', '/static/lugares/lugar_12.jpg', 'publicado', 2, TRUE),
    (13, 'transporte', 'Embarcadero Puerto Muelle Puno', 'Punto principal de salida de lanchas turísticas hacia Uros y Taquile.', 6, -15.8352, -70.0156, 'Av. Sesquicentenario s/n, Puno', '06:30 - 16:30', '+51 951 000 105', '/static/lugares/lugar_13.jpg', 'publicado', NULL, TRUE),
    (14, 'servicio', 'Casa del Artesano Puno (Muestra)', 'Tejidos de alpaca, cerámica tradicional y souvenirs locales.', 7, -15.8396, -70.0268, 'Jr. Lima 345, Puno', '09:00 - 20:00', '+51 951 000 106', '/static/lugares/lugar_14.jpg', 'publicado', 2, TRUE),
    (15, 'atractivo', 'Cerrito Huajsapata', 'Mirador histórico con monumento a Manco Cápac y vista al centro.', 3, -15.8432, -70.0298, 'Huajsapata, Puno', '07:00 - 18:30', '', '/static/lugares/lugar_15.jpg', 'publicado', NULL, TRUE)
ON CONFLICT (id) DO NOTHING;

INSERT INTO capitulos (id, lugar_id, orden, titulo, texto, consejo_guia) VALUES
    (1, 1, 1, 'El origen en la totora', 'Las comunidades Uros tejieron islas flotantes usando raíces de khili y cañas de totora para habitar el lago.', 'Lleva bloqueador y gorro: la radiación en el lago es alta incluso con frío.'),
    (2, 1, 2, 'Vida sobre el agua', 'Cada isla renueva periódicamente su capa superior de totora y mantiene escuelas, cocinas y miradores propios.', 'Prefiere embarcaciones formales desde el Puerto Muelle temprano por la mañana.'),
    (3, 2, 1, 'Catedral y piedra volcánica', 'La Basílica Catedral de Puno destaca por su portada barroca mestiza tallada en piedra durante el siglo XVIII.', 'Recorre el jirón Lima al atardecer cuando se iluminan las fachadas.'),
    (4, 5, 1, 'Chullpas frente al Umayo', 'Las torres funerarias de Sillustani alcanzan hasta 12 metros y muestran el paso de la cultura Colla a la Inca.', 'Camina despacio al subir por la altitud (casi 3,900 m s. n. m.).')
ON CONFLICT (id) DO NOTHING;

SELECT setval('usuarios_id_seq', COALESCE((SELECT MAX(id) FROM usuarios), 1));
SELECT setval('categorias_id_seq', COALESCE((SELECT MAX(id) FROM categorias), 1));
SELECT setval('lugares_id_seq', COALESCE((SELECT MAX(id) FROM lugares), 1));
SELECT setval('capitulos_id_seq', COALESCE((SELECT MAX(id) FROM capitulos), 1));
