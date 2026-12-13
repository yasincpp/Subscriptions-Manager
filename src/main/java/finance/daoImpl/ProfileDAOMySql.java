package finance.daoImpl;

import finance.dao.ProfileDAO;
import finance.model.Profile;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ProfileDAOMySql extends AbstractDAO implements ProfileDAO {

    public ProfileDAOMySql() throws SQLException {
        super();
    }

    @Override
    public void createProfile(String name) throws SQLException{
        String sql = "INSERT INTO profile (name) VALUES (?)";

        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setString(1, name);
            pst.executeUpdate();
        }
    }

    @Override
    public List<Profile> getAllProfiles() throws SQLException {
        String sql = "SELECT * FROM profile";
        List<Profile> profiles = new ArrayList<>();

        try (PreparedStatement pst = connection.prepareStatement(sql)) {

            try (ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {
                    int id = rs.getInt("id");
                    String name = rs.getString("name");
                    LocalDateTime createdAt = rs.getTimestamp("created_at").toLocalDateTime();
                    profiles.add(new Profile(id, name, createdAt));
                }
            }
        }
        return profiles;
    }

    @Override
    public Profile getProfileById(int id) throws SQLException {
        String sql = "SELECT * FROM profile WHERE id = ?";
        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setInt(1, id);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    String name = rs.getString("name");
                    LocalDateTime createdAt = rs.getTimestamp("created_at").toLocalDateTime();
                    return new Profile(id, name, createdAt);
                }
            }
        }
        return null;
    }

    @Override
    public void deleteProfile(int id) throws SQLException {
        String sql = "DELETE FROM profile WHERE id = ?";
        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setInt(1, id);
            pst.executeUpdate();
        }
    }
}