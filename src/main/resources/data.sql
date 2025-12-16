INSERT INTO Dish (id, name, dish_type) VALUES
(1, 'Salade fraîche', 'START'),
(2, 'Poulet grillé', 'MAIN'),
(1, 'Riz aux légumes', 'MAIN'),
(1, 'Gâteau aux chocolat', 'DESERT'),
(1, 'Salade de fruits', 'DESERT');

INSERT INTO Ingredient (id, name, price, category, id_dish) VALUES
(1, 'Laitue', 800.0, 'VEGETABLE',  1),
(2, 'Tomate', 600.0,'VEGETABLE', 1),
(3, 'Poulet', 4500.0,'ANIMAL', 2),
(4, 'Chocolat', 3000.0,'OTHER', 4),
(5, 'Beurre', 2500.0,'DAIRY', 4),