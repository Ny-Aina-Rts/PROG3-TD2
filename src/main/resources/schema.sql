CREATE TYPE Dish_type AS ENUM ('START', 'MAIN', 'DESERT');

CREATE TABLE Dish(
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL ,
    dish_type Dish_type NOT NULL
);

CREATE TYPE Category_type AS ENUM ('VEGETABLE', 'ANIMAL', 'MARINE', 'DAIRY', 'OTHER');

CREATE TABLE Ingredient (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE ,
    price NUMERIC(10,2) NOT NULL ,
    category Category_type NOT NULL ,
    id_dish INTEGER REFERENCES Dish(id)
);