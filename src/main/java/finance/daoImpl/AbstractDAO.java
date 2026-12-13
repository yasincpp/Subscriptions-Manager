package finance.daoImpl;


import finance.database.SingleConnection;
import java.sql.Connection;
import java.sql.SQLException;

public abstract class AbstractDAO {

    protected Connection connection;

    public AbstractDAO() throws SQLException {
        this.connection = SingleConnection.getConnection();
    }
}