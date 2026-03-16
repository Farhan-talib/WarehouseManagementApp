package in.co.sagarfood.warehousemanagement;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SQLHelper {
    private static final String DB_URL = "jdbc:sqlserver://68.178.161.89:1433;databaseName=sagarManagement;encrypt=false;";
    private static final String USERNAME = "sagarManagement";
    private static final String PASSWORD = "manageSagar@2022";
    public static Connection getConnection() {
        try {
            // Load SQL Server JDBC driver
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            // Establish and return the connection
            return DriverManager.getConnection(DB_URL, USERNAME, PASSWORD);
        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        }
        return null;
    }
    // Method to validate login
    // Modified version to return user data
    public static class root{
        public UserInfo ui;
    }
    public static class UserInfo {
        private boolean isValid = false;

        public UserInfo() {}
        public UserInfo(boolean isValid) { this.isValid = isValid; }

        private int userid;
        private String username;
        private String loginId;
        private String password;
        private String role;
        private String isActive;
        private String assignedGate;
        private int assignedGateId;

        public boolean isValid() {
            return isValid;
        }

        public void setValid(boolean valid) {
            isValid = valid;
        }

        public int getUserid() {
            return userid;
        }

        public void setUserid(int userid) {
            this.userid = userid;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getLoginId() {
            return loginId;
        }

        public void setLoginId(String loginId) {
            this.loginId = loginId;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }

        public String getIsActive() {
            return isActive;
        }

        public void setIsActive(String isActive) {
            this.isActive = isActive;
        }

        public String getAssignedGate() {
            return assignedGate;
        }

        public void setAssignedGate(String assignedGate) {
            this.assignedGate = assignedGate;
        }

        public int getAssignedGateId() {
            return assignedGateId;
        }

        public void setAssignedGateId(int assignedGateId) {
            this.assignedGateId = assignedGateId;
        }
    }
}
