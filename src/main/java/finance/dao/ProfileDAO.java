package finance.dao;

import finance.model.Profile;

import java.util.List;
import java.sql.SQLException;

public interface ProfileDAO {

    public void createProfile(String name) throws SQLException;

    public List<Profile> getAllProfiles() throws SQLException;

    public Profile getProfileById(int id) throws SQLException;

    public void deleteProfile(int id) throws SQLException;
    
}
