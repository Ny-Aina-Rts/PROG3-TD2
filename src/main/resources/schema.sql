CREATE TYPE dish_type AS ENUM ('START', 'MAIN', 'DESERT');

CREATE TABLE Dish(
    id SERIAL PRIMARY KEY,
    name VARCHAR(255),
    dish_type dish_type
);

CREATE TYPE ingredient_type AS ENUM ('VEGETABLE', 'ANIMAL', 'MARINE', 'DAIRY', 'OTHER');

CREATE TABLE Ingredient (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255),
    price NUMERIC(10,2),
    category ingredient_type,
    id_dish int
);