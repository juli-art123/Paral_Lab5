package ua.edu.nuos.paral_lab5.server.repository;

import ua.edu.nuos.paral_lab5.server.database.MySQLConnector;
import ua.edu.nuos.paral_lab5.server.model.ResidentType;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ResidentTypeRepository implements CrudRepository<ResidentType, Integer> {
    private ResidentType mapResidentType(ResultSet rs) throws SQLException {
        return new ResidentType(
                rs.getInt("resident_typeID"),
                rs.getString("name"),
                rs.getString("language")
        );
    }

    @Override
    public ResidentType findById(Integer id) {
        String query = "SELECT * FROM resident_type WHERE resident_typeID = ?";
        try (
                Connection conn = MySQLConnector.getConnection();
                PreparedStatement statement = conn.prepareStatement(query)
        ) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? mapResidentType(rs) : null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Не вдалося знайти запис про тип жителів за даним ID", e);
        }
    }

    @Override
    public List<ResidentType> findAll() {
        List<ResidentType> res = new ArrayList<>();
        try (
                Connection conn = MySQLConnector.getConnection();
                PreparedStatement statement = conn.prepareStatement("SELECT * FROM resident_type")
        ) {
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    res.add(mapResidentType(rs));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Не вдалося знайти записи про типи жителів", e);
        }
        return res;
    }

    @Override
    public ResidentType save(ResidentType entity) {
        String query = "INSERT INTO resident_type (name, language) VALUES (?, ?)";
        try (
                Connection conn = MySQLConnector.getConnection();
                PreparedStatement statement = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)
        ) {
            statement.setString(1, entity.getName());
            statement.setString(2, entity.getLanguage());
            statement.executeUpdate();
            try (ResultSet rs = statement.getGeneratedKeys()) {
                if (rs.next()) {
                    entity.setId(rs.getInt(1));
                    return entity;
                }
                throw new SQLException("Не вдалося отримати ID збереженого типу жителів");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Не вдалося зберегти запис про тип жителів", e);
        }
    }

    @Override
    public boolean update(ResidentType entity) {
        String query = "UPDATE resident_type SET name = ?, language = ? WHERE resident_typeID = ?";
        try (
                Connection conn = MySQLConnector.getConnection();
                PreparedStatement statement = conn.prepareStatement(query)
        ) {
            statement.setString(1, entity.getName());
            statement.setString(2, entity.getLanguage());
            statement.setInt(3, entity.getId());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Не вдалося оновити запис про тип жителів", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        try (
                Connection conn = MySQLConnector.getConnection();
                PreparedStatement statement = conn.prepareStatement("DELETE FROM resident_type WHERE resident_typeID = ?")
        ) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Не вдалося видалити запис про тип жителів", e);
        }
    }
}
