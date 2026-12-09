package ua.edu.nuos.paral_lab5.server.repository;

import ua.edu.nuos.paral_lab5.server.database.MySQLConnector;
import ua.edu.nuos.paral_lab5.server.model.Region;
import ua.edu.nuos.paral_lab5.server.model.ResidentType;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RegionRepository implements CrudRepository<Region, Integer> {
    private static final String SELECT_REGION = """
            SELECT
                regionID,
                region.name AS regionName,
                area,
            
                resident_type.resident_typeID,
                resident_type.name AS residentName,
                language
            FROM region
            LEFT JOIN resident_type USING (resident_typeID)
            """;

    private Region mapRegion(ResultSet rs) throws SQLException {
        ResidentType residentType = new ResidentType(
                rs.getInt("resident_typeID"),
                rs.getString("residentName"),
                rs.getString("language")
        );
        return new Region(
                rs.getInt("regionID"),
                rs.getString("regionName"),
                rs.getDouble("area"),
                residentType
        );
    }

    private void setRegionFields(PreparedStatement statement, Region entity) throws SQLException {
        statement.setString(1, entity.getName());
        statement.setDouble(2, entity.getArea());
        statement.setInt(3, entity.getResidentType().getId());
    }

    @Override
    public Region findById(Integer id) {
        try (
                Connection conn = MySQLConnector.getConnection();
                PreparedStatement statement = conn.prepareStatement(SELECT_REGION + " WHERE regionID = ?")
        ) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? mapRegion(rs) : null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Не вдалося знайти регіон за ID", e);
        }
    }

    @Override
    public List<Region> findAll() {
        List<Region> res = new ArrayList<>();
        try (
                Connection conn = MySQLConnector.getConnection();
                PreparedStatement statement = conn.prepareStatement(SELECT_REGION)
        ) {
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    res.add(mapRegion(rs));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Не вдалося отримати список регіонів", e);
        }
        return res;
    }

    @Override
    public Region save(Region entity) {
        String query = "INSERT INTO region (name, area, resident_typeID) VALUES (?, ?, ?)";
        try (
                Connection conn = MySQLConnector.getConnection();
                PreparedStatement statement = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)
        ) {
            setRegionFields(statement, entity);
            statement.executeUpdate();
            try (ResultSet rs = statement.getGeneratedKeys()) {
                if (rs.next()) {
                    entity.setId(rs.getInt(1));
                    return entity;
                }
                throw new SQLException("Не вдалося отримати ID збереженого регіону");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Не вдалося зберегти запис про регіон", e);
        }
    }

    @Override
    public boolean update(Region entity) {
        String query = "UPDATE region SET name = ?, area = ?, resident_typeID = ? WHERE regionID = ?";
        try (
                Connection conn = MySQLConnector.getConnection();
                PreparedStatement statement = conn.prepareStatement(query)
        ) {
            setRegionFields(statement, entity);
            statement.setInt(4, entity.getId());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Не вдалося оновити запис про регіон", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        try (
                Connection conn = MySQLConnector.getConnection();
                PreparedStatement statement = conn.prepareStatement("DELETE FROM region WHERE regionID = ?")
        ) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Не вдалося видалити запис про регіон", e);
        }
    }
}
