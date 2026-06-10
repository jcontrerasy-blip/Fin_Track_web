INSERT INTO categories (id, name, type, icon, description)
VALUES
    (1,  'Salario',         'INCOME',  '💼', 'Ingresos por trabajo o empleo'),
    (2,  'Freelance',       'INCOME',  '💻', 'Trabajos puntuales o proyectos independientes'),
    (3,  'Inversiones',     'INCOME',  '📈', 'Ganancias por inversiones o dividendos'),
    (4,  'Bonificacion',    'INCOME',  '🎁', 'Bonos, regalos o dinero extra'),
    (5,  'Otros Ingresos',  'INCOME',  '💰', 'Ingresos no clasificados'),
    (6,  'Alimentacion',    'EXPENSE', '🍔', 'Comidas, compras de comestibles, restaurantes'),
    (7,  'Transporte',      'EXPENSE', '🚗', 'Gasolina, transporte publico, taxis'),
    (8,  'Entretenimiento', 'EXPENSE', '🎬', 'Cine, juegos, suscripciones, salidas'),
    (9,  'Servicios',       'EXPENSE', '📱', 'Luz, agua, internet, telefonia'),
    (10, 'Otros Gastos',    'EXPENSE', '🛒', 'Gastos no clasificados'),
    (11, 'Sin Clasificar',  'OTHER',   '❓', 'Para transacciones sin categoria especifica')
ON CONFLICT (id) DO NOTHING;