package school.hei;

import java.sql.*;
import java.util.*;

public class DataRetriever {
    private DBConnection dbConnection;

    public DataRetriever(DBConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    public Dish findDishById(Integer id) throws SQLException {
        try (Connection conn = dbConnection.getDBConnection()) {
            try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM dish WHERE id = ?")) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        Dish dish = new Dish(rs.getInt("id"), rs.getString("name"), DishTypeEnum.valueOf(rs.getString("dish_type")));
                        try (PreparedStatement ingPs = conn.prepareStatement("SELECT * FROM ingredient WHERE id_dish = ?")) {
                            ingPs.setInt(1, id);
                            try (ResultSet ingRs = ingPs.executeQuery()) {
                                while (ingRs.next()) {
                                    Ingredient ing = new Ingredient(
                                            ingRs.getInt("id"),
                                            ingRs.getString("name"),
                                            ingRs.getDouble("price"),
                                            CategoryEnum.valueOf(ingRs.getString("category"))
                                    );
                                    dish.addIngredient(ing);
                                }
                            }
                        }
                        return dish;
                    }
                }
            }
            return null;
        }
    }

    public List<Ingredient> findIngredients(int page, int size) throws SQLException {
        int offset = (page - 1) * size;
        try (Connection conn = dbConnection.getDBConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM ingredient ORDER BY id LIMIT ? OFFSET ?")) {
            ps.setInt(1, size);
            ps.setInt(2, offset);
            try (ResultSet rs = ps.executeQuery()) {
                List<Ingredient> ingredients = new ArrayList<>();
                while (rs.next()) {
                    ingredients.add(new Ingredient(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getDouble("price"),
                            CategoryEnum.valueOf(rs.getString("category"))
                    ));
                }
                return ingredients;
            }
        }
    }

    public void createIngredients(List<Ingredient> newIngredients) throws SQLException {
        try (Connection conn = dbConnection.getDBConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement checkPs = conn.prepareStatement("SELECT COUNT(*) FROM ingredient WHERE name = ?");
                 PreparedStatement insertPs = conn.prepareStatement("INSERT INTO ingredient (name, price, category, id_dish) VALUES (?, ?, ?, ?)")) {
                for (Ingredient ing : newIngredients) {
                    checkPs.setString(1, ing.getName());
                    try (ResultSet rs = checkPs.executeQuery()) {
                        if (rs.next() && rs.getInt(1) > 0) {
                            throw new RuntimeException("Ingredient with name '" + ing.getName() + "' already exists.");
                        }
                    }
                    insertPs.setString(1, ing.getName());
                    insertPs.setDouble(2, ing.getPrice());
                    insertPs.setString(3, ing.getCategory().name());
                    if (ing.getDish() != null) {
                        insertPs.setInt(4, ing.getDish().getId());
                    } else {
                        insertPs.setNull(4, Types.INTEGER);
                    }
                    insertPs.executeUpdate();
                }
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw new RuntimeException(e);
            }
        }
    }

    public Dish saveDish(Dish dishToSave) throws SQLException {
        try (Connection conn = dbConnection.getDBConnection()) {
            conn.setAutoCommit(false);
            try {
                int dishId = dishToSave.getId();
                if (dishId == 0) {  // Assuming id == 0 means new dish
                    try (PreparedStatement ps = conn.prepareStatement("INSERT INTO dish (name, dish_type) VALUES (?, ?) RETURNING id")) {
                        ps.setString(1, dishToSave.getName());
                        ps.setString(2, dishToSave.getDishType().name());
                        try (ResultSet rs = ps.executeQuery()) {
                            if (rs.next()) {
                                dishId = rs.getInt("id");
                                dishToSave.setId(dishId);
                            } else {
                                throw new SQLException("Dish insertion failed, no ID returned.");
                            }
                        }
                    }
                }
                // Save ingredients with checks
                try (PreparedStatement checkPs = conn.prepareStatement("SELECT COUNT(*) FROM ingredient WHERE name = ?");
                     PreparedStatement insertPs = conn.prepareStatement("INSERT INTO ingredient (name, price, category, id_dish) VALUES (?, ?, ?, ?)")) {
                    for (Ingredient ing : dishToSave.getIngredients()) {
                        checkPs.setString(1, ing.getName());
                        try (ResultSet rs = checkPs.executeQuery()) {
                            if (rs.next() && rs.getInt(1) > 0) {
                                throw new RuntimeException("Ingredient with name '" + ing.getName() + "' already exists.");
                            }
                        }
                        insertPs.setString(1, ing.getName());
                        insertPs.setDouble(2, ing.getPrice());
                        insertPs.setString(3, ing.getCategory().name());
                        insertPs.setInt(4, dishId);
                        insertPs.executeUpdate();
                    }
                }
                conn.commit();
                return dishToSave;
            } catch (Exception e) {
                conn.rollback();
                throw new RuntimeException(e);
            }
        }
    }

    public List<Dish> findDishesByIngredientName(String ingredientName) throws SQLException {
        Set<Integer> dishIds = new HashSet<>();
        try (Connection conn = dbConnection.getDBConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT id_dish FROM ingredient WHERE name = ?")) {
            ps.setString(1, ingredientName);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    dishIds.add(rs.getInt("id_dish"));
                }
            }
        }
        List<Dish> dishes = new ArrayList<>();
        for (Integer did : dishIds) {
            Dish dish = findDishById(did);
            if (dish != null) {
                dishes.add(dish);
            }
        }
        return dishes;
    }

    public List<Ingredient> findIngredientsByCriteria(String dishName, int page, int size) throws SQLException {
        int offset = (page - 1) * size;
        try (Connection conn = dbConnection.getDBConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT i.* FROM ingredient i JOIN dish d ON i.id_dish = d.id WHERE d.name ILIKE ? ORDER BY i.id LIMIT ? OFFSET ?")) {
            ps.setString(1, "%" + dishName + "%");
            ps.setInt(2, size);
            ps.setInt(3, offset);
            try (ResultSet rs = ps.executeQuery()) {
                List<Ingredient> ingredients = new ArrayList<>();
                while (rs.next()) {
                    ingredients.add(new Ingredient(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getDouble("price"),
                            CategoryEnum.valueOf(rs.getString("category"))
                    ));
                }
                return ingredients;
            }
        }
    }
}