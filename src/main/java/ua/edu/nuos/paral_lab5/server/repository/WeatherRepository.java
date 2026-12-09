package ua.edu.nuos.paral_lab5.server.repository;

import ua.edu.nuos.paral_lab5.server.database.MySQLConnector;
import ua.edu.nuos.paral_lab5.shared.dto.AvgTemperatureByRegionAreaDTO;
import ua.edu.nuos.paral_lab5.shared.dto.WeatherDTO;
import ua.edu.nuos.paral_lab5.server.model.Region;
import ua.edu.nuos.paral_lab5.server.model.ResidentType;
import ua.edu.nuos.paral_lab5.server.model.Weather;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class WeatherRepository implements CrudRepository<Weather, Integer> {
    private static final String SELECT_WEATHER = """
            SELECT
                weatherID,
                date,
                temperature,
                weather.precipitation,
            
                region.regionID,
                region.name AS regionName,
                area,
            
                resident_type.resident_typeID,
                resident_type.name AS residentName,
                language
            FROM weather
            LEFT JOIN region USING (regionID)
            LEFT JOIN resident_type USING (resident_typeID)
            """;

    private Weather mapWeather(ResultSet rs) throws SQLException {
        ResidentType residentType = new ResidentType(
                rs.getInt("resident_typeID"),
                rs.getString("residentName"),
                rs.getString("language")
        );
        Region region = new Region(
                rs.getInt("regionID"),
                rs.getString("regionName"),
                rs.getDouble("area"),
                residentType
        );
        return new Weather(
                rs.getInt("weatherID"),
                region,
                rs.getDate("date").toLocalDate(),
                rs.getInt("temperature"),
                rs.getString("precipitation")
        );
    }

    private void setWeatherFields(PreparedStatement statement, Weather entity) throws SQLException {
        statement.setInt(1, entity.getRegion().getId());
        statement.setDate(2, Date.valueOf(entity.getDate()));
        statement.setInt(3, entity.getTemperature());
        statement.setString(4, entity.getPrecipitation());
    }

    @Override
    public Weather findById(Integer id) {
        try (
                Connection conn = MySQLConnector.getConnection();
                PreparedStatement statement = conn.prepareStatement(SELECT_WEATHER + " WHERE weatherID = ?")
        ) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? mapWeather(rs) : null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Не вдалося знайти запис про погоду за ID", e);
        }
    }

    @Override
    public List<Weather> findAll() {
        List<Weather> res = new ArrayList<>();
        try (
                Connection conn = MySQLConnector.getConnection();
                PreparedStatement statement = conn.prepareStatement(SELECT_WEATHER)
        ) {
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    res.add(mapWeather(rs));
               }
           }
        } catch (SQLException e) {
            throw new IllegalStateException("Не вдалося знайти записи про погоду", e);
        }
        return res;
    }

    @Override
    public Weather save(Weather entity) {
        String query = "INSERT INTO weather (regionID, date, temperature, precipitation) VALUES (?, ?, ?, ?)";
        try (
                Connection conn = MySQLConnector.getConnection();
                PreparedStatement statement = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)
        ) {
            setWeatherFields(statement, entity);
            statement.executeUpdate();
            try (ResultSet rs = statement.getGeneratedKeys()) {
                if (rs.next()) {
                    entity.setId(rs.getInt(1));
                    return entity;
                }
                throw new SQLException("Не вдалося отримати ID збереженої погоди");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Не вдалося зберегти запис про погоду", e);
        }
    }

    @Override
    public boolean update(Weather entity) {
        String query = """
                UPDATE weather
                SET
                    regionID = ?,
                    date = ?,
                    temperature = ?,
                    precipitation = ?
                WHERE weatherID = ?
                """;
        try (
                Connection conn = MySQLConnector.getConnection();
                PreparedStatement statement = conn.prepareStatement(query)
        ) {
            setWeatherFields(statement, entity);
            statement.setInt(5, entity.getId());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Не вдалося оновити запис про погоду", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        try (
                Connection conn = MySQLConnector.getConnection();
                PreparedStatement statement = conn.prepareStatement("DELETE FROM weather WHERE weatherID = ?")
        ) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Не вдалося видалити запис про погоду", e);
        }
    }

    public List<WeatherDTO> getWeatherByRegion(String regionName) {
        String query = """
             SELECT weather.*
             FROM weather
             JOIN region USING (regionID)
             WHERE region.name = ?
             ORDER BY weather.date
             """;
        List<WeatherDTO> res = new ArrayList<>();
        try (
                Connection conn = MySQLConnector.getConnection();
                PreparedStatement statement = conn.prepareStatement(query)
        ) {
            statement.setString(1, regionName);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    res.add(new WeatherDTO(
                            rs.getInt("weatherID"),
                            regionName,
                            rs.getDate("date").toLocalDate(),
                            rs.getInt("temperature"),
                            rs.getString("precipitation")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return res;
    }

    public List<WeatherDTO> getSnowyColdDates(String regionName, int t) {
        String query = """
            SELECT weather.*
            FROM weather
            JOIN region USING (regionID)
            WHERE
                region.name = ?
                AND temperature < ?
                AND precipitation = 'сніг'
            ORDER BY weather.date
            """;
        List<WeatherDTO> res = new ArrayList<>();
        try (
               Connection conn = MySQLConnector.getConnection();
               PreparedStatement statement = conn.prepareStatement(query)
        ) {
            statement.setString(1, regionName);
            statement.setInt(2, t);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    res.add(new WeatherDTO(
                            rs.getInt("weatherID"),
                            regionName,
                            rs.getDate("date").toLocalDate(),
                            rs.getInt("temperature"),
                            rs.getString("precipitation")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return res;
    }

    public List<WeatherDTO> getWeatherByRegionLanguage(String language) {
        String query = """
            SELECT
                weatherID,
                region.name as regionName,
                date,
                temperature,
                precipitation
            FROM weather
            JOIN region USING (regionID)
            JOIN resident_type USING (resident_typeID)
            WHERE
                resident_type.language = ?
                AND weather.date BETWEEN CURRENT_DATE - INTERVAL 6 DAY AND CURRENT_DATE
            ORDER BY region.name, weather.date
            """;
        List<WeatherDTO> res = new ArrayList<>();
        try (
                Connection conn = MySQLConnector.getConnection();
                PreparedStatement statement = conn.prepareStatement(query)
        ) {
            statement.setString(1, language);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    res.add(new WeatherDTO(
                            rs.getInt("weatherID"),
                            rs.getString("regionName"),
                            rs.getDate("date").toLocalDate(),
                            rs.getInt("temperature"),
                            rs.getString("precipitation")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return res;
    }

    public List<AvgTemperatureByRegionAreaDTO> getAvgTemperatureByRegionAreaGreaterThan(double area) {
        String query = """
            SELECT
                region.name as regionName,
                area,
                AVG(temperature) as avgTemperature
            FROM weather
            JOIN region USING (regionID)
            WHERE
                area > ?
                AND weather.date BETWEEN CURRENT_DATE - INTERVAL 6 DAY AND CURRENT_DATE
            GROUP BY region.regionID, region.name, region.area
            """;
        List<AvgTemperatureByRegionAreaDTO> res = new ArrayList<>();
        try (
                Connection conn = MySQLConnector.getConnection();
                PreparedStatement statement = conn.prepareStatement(query)
        ) {
            statement.setDouble(1, area);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    res.add(new AvgTemperatureByRegionAreaDTO(
                            rs.getString("regionName"),
                            rs.getDouble("area"),
                            rs.getDouble("avgTemperature")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return res;
    }
}
