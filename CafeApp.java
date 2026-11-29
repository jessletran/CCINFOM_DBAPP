import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.table.DefaultTableModel;

class TableData {
    String[] columns;
    ArrayList<String[]> rows;

    public TableData(String[] columns) {
        this.columns = columns;
        this.rows = new ArrayList<String[]>();
    }
}

class Database {
    private String url = "jdbc:mysql://localhost:3306/pc_gaming_cafe?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&tinyInt1isBit=false";
    private String user = "root";
    private String password = "Remind30!@Momer1";
    private Connection connection = null;

    public String connect() {
        try {
            connection = DriverManager.getConnection(url, user, password);
            return "";
        } catch (SQLException e) {
            return e.getMessage();
        }
    }

    public TableData makeMessage(String text) {
        TableData table = new TableData(new String[] { "result" });
        table.rows.add(new String[] { text });
        return table;
    }

    public ArrayList<TableData> callProcedure(String name, String[] params) {
        ArrayList<TableData> results = new ArrayList<TableData>();

        if (connection == null) {
            results.add(makeMessage("No database connection."));
            return results;
        }

        String call = "CALL " + name + "(";
        for (int i = 0; i < params.length; i++) {
            if (i > 0) {
                call = call + ",";
            }
            call = call + "?";
        }
        call = call + ")";

        try {
            PreparedStatement statement = connection.prepareStatement(call);
            for (int i = 0; i < params.length; i++) {
                statement.setString(i + 1, params[i]);
            }

            boolean hasResult = statement.execute();
            int updateCount = statement.getUpdateCount();

            while (hasResult || updateCount != -1) {
                if (hasResult) {
                    ResultSet rs = statement.getResultSet();
                    ResultSetMetaData meta = rs.getMetaData();
                    int count = meta.getColumnCount();

                    String[] columns = new String[count];
                    for (int i = 0; i < count; i++) {
                        columns[i] = meta.getColumnLabel(i + 1);
                    }

                    TableData table = new TableData(columns);
                    while (rs.next()) {
                        String[] row = new String[count];
                        for (int i = 0; i < count; i++) {
                            String value = rs.getString(i + 1);
                            if (value == null) {
                                value = "";
                            }
                            row[i] = value;
                        }
                        table.rows.add(row);
                    }
                    results.add(table);
                    rs.close();
                }
                hasResult = statement.getMoreResults();
                updateCount = statement.getUpdateCount();
            }
            statement.close();
        } catch (SQLException e) {
            results.clear();
            results.add(makeMessage("Database error: " + e.getMessage()));
        }

        return results;
    }
}

class CafeLogic {
    private Database db;

    public CafeLogic(Database db) {
        this.db = db;
    }

    public boolean isWholeNumber(String text) {
        try {
            int number = Integer.parseInt(text.trim());
            if (number < 0) {
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private boolean isNumber(String text) {
        try {
            double number = Double.parseDouble(text.trim());
            if (number < 0) {
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private boolean isDate(String text) {
        try {
            LocalDate.parse(text);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    private ArrayList<TableData> errorResult(String text) {
        ArrayList<TableData> results = new ArrayList<TableData>();
        results.add(db.makeMessage(text));
        return results;
    }

    private String message(ArrayList<TableData> results) {
        if (results.size() == 0) {
            return "No response from the database.";
        }
        TableData table = results.get(0);
        if (table.rows.size() == 0) {
            return "No response from the database.";
        }
        String[] row = table.rows.get(0);
        String text = row[0];
        for (int i = 1; i < row.length; i++) {
            text = text + " (" + table.columns[i] + ": " + row[i] + ")";
        }
        return text;
    }

    private boolean isEmptyResult(ArrayList<TableData> results) {
        if (results.size() == 0) {
            return true;
        }
        if (results.get(0).rows.size() == 0) {
            return true;
        }
        return false;
    }

    private int findRowById(TableData table, String id) {
        for (int i = 0; i < table.rows.size(); i++) {
            String[] row = table.rows.get(i);
            if (row.length > 0 && row[0].equals(id)) {
                return i;
            }
        }
        return -1;
    }

    private ArrayList<TableData> viewById(String listProcedure, String viewProcedure, String id, String label) {
        id = id.trim();
        if (!isWholeNumber(id)) {
            return errorResult(label + " ID must be a whole number.");
        }
        id = String.valueOf(Integer.parseInt(id));
        ArrayList<TableData> all = db.callProcedure(listProcedure, new String[] {});
        if (isEmptyResult(all) || findRowById(all.get(0), id) < 0) {
            return errorResult(label + " not found.");
        }
        ArrayList<TableData> results = db.callProcedure(viewProcedure, new String[] { id });
        if (isEmptyResult(results)) {
            return errorResult(label + " not found.");
        }
        return results;
    }

    private String runById(String procedure, String id, String label) {
        id = id.trim();
        if (!isWholeNumber(id)) {
            return label + " ID must be a whole number.";
        }
        return message(db.callProcedure(procedure, new String[] { id }));
    }

    private ArrayList<TableData> listById(String procedure, String id, String label) {
        id = id.trim();
        if (!isWholeNumber(id)) {
            return errorResult(label + " ID must be a whole number.");
        }
        return db.callProcedure(procedure, new String[] { id });
    }

    private ArrayList<TableData> listByDate(String procedure, String date) {
        date = date.trim();
        if (!isDate(date)) {
            return errorResult("Please choose a valid date.");
        }
        ArrayList<TableData> results = db.callProcedure(procedure, new String[] { date });
        if (isEmptyResult(results)) {
            return errorResult("No records found on " + date + ".");
        }
        return results;
    }

    private ArrayList<TableData> listByValue(String procedure, String value) {
        return db.callProcedure(procedure, new String[] { value });
    }

    private TableData columnRange(TableData source, int from, int to) {
        String[] columns = new String[to - from + 1];
        for (int i = from; i <= to; i++) {
            columns[i - from] = source.columns[i];
        }
        TableData part = new TableData(columns);
        for (int r = 0; r < source.rows.size(); r++) {
            String[] sourceRow = source.rows.get(r);
            String[] row = new String[columns.length];
            for (int i = from; i <= to; i++) {
                row[i - from] = sourceRow[i];
            }
            part.rows.add(row);
        }
        return part;
    }

    private TableData addRank(TableData table) {
        String[] columns = new String[table.columns.length + 1];
        columns[0] = "rank";
        for (int i = 0; i < table.columns.length; i++) {
            columns[i + 1] = table.columns[i];
        }
        TableData ranked = new TableData(columns);
        for (int r = 0; r < table.rows.size(); r++) {
            String[] oldRow = table.rows.get(r);
            String[] row = new String[columns.length];
            row[0] = String.valueOf(r + 1);
            for (int i = 0; i < oldRow.length; i++) {
                row[i + 1] = oldRow[i];
            }
            ranked.rows.add(row);
        }
        return ranked;
    }

    private int findColumn(TableData table, String name, int fallback) {
        for (int i = 0; i < table.columns.length; i++) {
            if (table.columns[i].toLowerCase().indexOf(name) >= 0) {
                return i;
            }
        }
        return fallback;
    }

    private int compareKeys(String first, String second, boolean numeric) {
        if (numeric) {
            int a = Integer.parseInt(first.trim());
            int b = Integer.parseInt(second.trim());
            if (a < b) {
                return -1;
            }
            if (a > b) {
                return 1;
            }
            return 0;
        }
        return first.trim().toLowerCase().compareTo(second.trim().toLowerCase());
    }

    private ArrayList<String[]> sortRows(TableData table, int column, boolean numeric) {
        ArrayList<String[]> sorted = new ArrayList<String[]>();
        for (int i = 0; i < table.rows.size(); i++) {
            String[] row = table.rows.get(i);
            boolean usable = row.length > column;
            if (usable && numeric && !isWholeNumber(row[column])) {
                usable = false;
            }
            if (usable) {
                sorted.add(row);
                int j = sorted.size() - 1;
                while (j > 0 && compareKeys(sorted.get(j - 1)[column], sorted.get(j)[column], numeric) > 0) {
                    String[] temp = sorted.get(j - 1);
                    sorted.set(j - 1, sorted.get(j));
                    sorted.set(j, temp);
                    j--;
                }
            }
        }
        return sorted;
    }

    private int binarySearch(ArrayList<String[]> rows, int column, String key, boolean numeric) {
        int low = 0;
        int high = rows.size() - 1;
        while (low <= high) {
            int middle = (low + high) / 2;
            int compare = compareKeys(rows.get(middle)[column], key, numeric);
            if (compare == 0) {
                return middle;
            } else if (compare < 0) {
                low = middle + 1;
            } else {
                high = middle - 1;
            }
        }
        return -1;
    }

    private ArrayList<TableData> searchList(String listProcedure, String columnName, String key, String what) {
        key = key.trim();
        if (key.length() == 0) {
            return errorResult("Please type something to search.");
        }
        boolean numeric = columnName.equals("id");
        if (numeric) {
            if (!isWholeNumber(key)) {
                return errorResult("ID must be a whole number.");
            }
            key = String.valueOf(Integer.parseInt(key));
        }

        ArrayList<TableData> all = db.callProcedure(listProcedure, new String[] {});
        if (isEmptyResult(all)) {
            return errorResult("No " + what + " found for " + key + ".");
        }
        TableData table = all.get(0);
        if (table.columns.length == 1 && table.columns[0].equals("result")) {
            return all;
        }

        int column = 0;
        if (!numeric) {
            column = findColumn(table, columnName, 1);
        }
        ArrayList<String[]> sorted = sortRows(table, column, numeric);
        int index = binarySearch(sorted, column, key, numeric);
        if (index < 0) {
            return errorResult("No " + what + " found for " + key + ".");
        }

        TableData found = new TableData(table.columns);
        found.rows.add(sorted.get(index));
        ArrayList<TableData> results = new ArrayList<TableData>();
        results.add(found);
        return results;
    }

    public ArrayList<TableData> searchCustomerById(String id) {
        return searchList("sp_list_customers", "id", id, "customer");
    }

    public ArrayList<TableData> searchCustomerByUsername(String username) {
        return searchList("sp_list_customers", "username", username, "customer");
    }

    public ArrayList<TableData> searchStationById(String id) {
        return searchList("sp_list_stations", "id", id, "station");
    }

    public ArrayList<TableData> searchSessionById(String id) {
        return searchList("sp_list_sessions", "id", id, "session");
    }

    public ArrayList<TableData> searchMenuItemById(String id) {
        return searchList("sp_list_menu_items", "id", id, "menu item");
    }

    public ArrayList<TableData> searchOrderById(String id) {
        return searchList("sp_list_orders", "id", id, "order");
    }

    public String checkCustomer(String username, String lastName, String firstName, String email, String contact) {
        if (username.trim().length() == 0 || lastName.trim().length() == 0 || firstName.trim().length() == 0 || email.trim().length() == 0 || contact.trim().length() == 0) {
            return "Please fill in all customer fields.";
        }
        if (email.trim().indexOf("@") < 1 || email.trim().indexOf(".") < 0) {
            return "Email is not valid.";
        }
        return "";
    }

    public String checkMenuItem(String name) {
        if (name.trim().length() == 0) {
            return "Item name is required.";
        }
        return "";
    }

    public String addCustomer(String username, String lastName, String firstName, String email, String contact, String startDate) {
        String error = checkCustomer(username, lastName, firstName, email, contact);
        if (error.length() > 0) {
            return error;
        }
        startDate = startDate.trim();
        if (!isDate(startDate)) {
            return "Membership start date is not valid.";
        }
        String[] params = { username.trim(), lastName.trim(), firstName.trim(), email.trim(), contact.trim(), startDate };
        return message(db.callProcedure("sp_add_customer", params));
    }

    public String updateCustomer(String id, String username, String lastName, String firstName, String email, String contact, String startDate, String active) {
        id = id.trim();
        if (!isWholeNumber(id)) {
            return "Customer ID must be a whole number.";
        }
        String error = checkCustomer(username, lastName, firstName, email, contact);
        if (error.length() > 0) {
            return error;
        }
        startDate = startDate.trim();
        if (!isDate(startDate)) {
            return "Membership start date is not valid.";
        }
        String[] params = { id, username.trim(), lastName.trim(), firstName.trim(), email.trim(), contact.trim(), startDate, active };
        return message(db.callProcedure("sp_update_customer", params));
    }

    public String deleteCustomer(String id) {
        return runById("sp_delete_customer", id, "Customer");
    }

    public ArrayList<TableData> viewCustomer(String id) {
        return viewById("sp_list_customers", "sp_view_customer", id, "Customer");
    }

    public ArrayList<TableData> listCustomers() {
        return db.callProcedure("sp_list_customers", new String[] {});
    }

    public ArrayList<TableData> listCustomersByActive(String active) {
        return listByValue("sp_list_customers_by_active", active);
    }

    public ArrayList<TableData> listCustomersByMembership(String month, String year) {
        if (!isWholeNumber(month) || !isWholeNumber(year)) {
            return errorResult("Month and year must be numbers.");
        }
        return db.callProcedure("sp_list_customers_by_membership", new String[] { month, year });
    }

    public ArrayList<TableData> listCustomersBySessionDate(String date) {
        return listByDate("sp_list_customers_by_session_date", date);
    }

    public String addStation(String tier) {
        return message(db.callProcedure("sp_add_station", new String[] { tier }));
    }

    public String updateStation(String id, String tier, String status) {
        id = id.trim();
        if (!isWholeNumber(id)) {
            return "Station ID must be a whole number.";
        }
        return message(db.callProcedure("sp_update_station", new String[] { id, tier, status }));
    }

    public String deleteStation(String id) {
        return runById("sp_delete_station", id, "Station");
    }

    public ArrayList<TableData> viewStation(String id) {
        return viewById("sp_list_stations", "sp_view_station", id, "Station");
    }

    public ArrayList<TableData> listStations() {
        return db.callProcedure("sp_list_stations", new String[] {});
    }

    public ArrayList<TableData> listStationsByTier(String tier) {
        return listByValue("sp_list_stations_by_tier", tier);
    }

    public ArrayList<TableData> listStationsByStatus(String status) {
        return listByValue("sp_list_stations_by_status", status);
    }

    public boolean hasOpenSession(String customerId) {
        ArrayList<TableData> results = listSessionsByCustomer(customerId);
        if (isEmptyResult(results)) {
            return false;
        }
        TableData table = results.get(0);
        int endColumn = findColumn(table, "end", -1);
        if (endColumn < 0) {
            return false;
        }
        for (int i = 0; i < table.rows.size(); i++) {
            String[] row = table.rows.get(i);
            if (row.length > endColumn && row[endColumn].length() == 0) {
                return true;
            }
        }
        return false;
    }

    public String checkIn(String customerId, String stationId) {
        customerId = customerId.trim();
        stationId = stationId.trim();
        if (!isWholeNumber(customerId)) {
            return "Customer ID must be a whole number.";
        }
        if (!isWholeNumber(stationId)) {
            return "Station ID must be a whole number.";
        }
        if (hasOpenSession(customerId)) {
            return "This customer already has an open session. Check out first.";
        }
        return message(db.callProcedure("sp_check_in", new String[] { customerId, stationId }));
    }

    public String checkOut(String sessionId) {
        return runById("sp_check_out", sessionId, "Session");
    }

    public String updatePaymentStatus(String sessionId, String status) {
        sessionId = sessionId.trim();
        if (!isWholeNumber(sessionId)) {
            return "Session ID must be a whole number.";
        }
        return message(db.callProcedure("sp_update_payment_status", new String[] { sessionId, status }));
    }

    public String deleteSession(String sessionId) {
        return runById("sp_delete_session", sessionId, "Session");
    }

    public ArrayList<TableData> viewSession(String id) {
        return viewById("sp_list_sessions", "sp_view_session", id, "Session");
    }

    public ArrayList<TableData> listSessions() {
        return db.callProcedure("sp_list_sessions", new String[] {});
    }

    public ArrayList<TableData> listSessionsByDate(String date) {
        return listByDate("sp_list_sessions_by_date", date);
    }

    public ArrayList<TableData> listSessionsByTier(String tier) {
        return listByValue("sp_list_sessions_by_tier", tier);
    }

    public ArrayList<TableData> listSessionsByPayment(String status) {
        return listByValue("sp_list_sessions_by_payment", status);
    }

    public ArrayList<TableData> listSessionsByCustomer(String customerId) {
        return listById("sp_list_sessions_by_customer", customerId, "Customer");
    }

    public String addMenuItem(String name, String category, String price, String stock) {
        String error = checkMenuItem(name);
        if (error.length() > 0) {
            return error;
        }
        price = price.trim();
        stock = stock.trim();
        if (!isNumber(price)) {
            return "Unit price must be a number.";
        }
        if (!isWholeNumber(stock)) {
            return "Quantity in stock must be a whole number.";
        }
        return message(db.callProcedure("sp_add_menu_item", new String[] { name.trim(), category, price, stock }));
    }

    public String updateMenuItem(String id, String name, String category, String price, String stock, String discontinued) {
        id = id.trim();
        if (!isWholeNumber(id)) {
            return "Item ID must be a whole number.";
        }
        String error = checkMenuItem(name);
        if (error.length() > 0) {
            return error;
        }
        price = price.trim();
        stock = stock.trim();
        if (!isNumber(price)) {
            return "Unit price must be a number.";
        }
        if (!isWholeNumber(stock)) {
            return "Quantity in stock must be a whole number.";
        }
        String[] params = { id, name.trim(), category, price, stock, discontinued };
        return message(db.callProcedure("sp_update_menu_item", params));
    }

    public String deleteMenuItem(String id) {
        return runById("sp_delete_menu_item", id, "Item");
    }

    public ArrayList<TableData> viewMenuItem(String id) {
        return viewById("sp_list_menu_items", "sp_view_menu_item", id, "Item");
    }

    public ArrayList<TableData> listMenuItems() {
        return db.callProcedure("sp_list_menu_items", new String[] {});
    }

    public ArrayList<TableData> listMenuItemsByCategory(String category) {
        return listByValue("sp_list_menu_items_by_category", category);
    }

    public ArrayList<TableData> listDiscontinuedMenuItems() {
        return db.callProcedure("sp_list_discontinued_menu_items", new String[] {});
    }

    public ArrayList<TableData> listMenuItemsLowStock(String quantity) {
        quantity = quantity.trim();
        if (!isWholeNumber(quantity)) {
            return errorResult("Stock number must be a whole number.");
        }
        return db.callProcedure("sp_list_menu_items_low_stock", new String[] { quantity });
    }

    private String checkQuantity(String quantity) {
        if (!isWholeNumber(quantity)) {
            return "Quantity must be a whole number.";
        }
        if (Integer.parseInt(quantity.trim()) < 1) {
            return "Quantity must be at least 1.";
        }
        return "";
    }

    public String addOrder(String sessionId, String itemId, String quantity) {
        sessionId = sessionId.trim();
        itemId = itemId.trim();
        quantity = quantity.trim();
        if (!isWholeNumber(sessionId)) {
            return "Session ID must be a whole number.";
        }
        if (!isWholeNumber(itemId)) {
            return "Item ID must be a whole number.";
        }
        String error = checkQuantity(quantity);
        if (error.length() > 0) {
            return error;
        }
        return message(db.callProcedure("sp_add_order", new String[] { sessionId, itemId, quantity }));
    }

    public String updateOrderQuantity(String orderId, String quantity) {
        orderId = orderId.trim();
        quantity = quantity.trim();
        if (!isWholeNumber(orderId)) {
            return "Order ID must be a whole number.";
        }
        String error = checkQuantity(quantity);
        if (error.length() > 0) {
            return error;
        }
        return message(db.callProcedure("sp_update_order_quantity", new String[] { orderId, quantity }));
    }

    public String deleteOrder(String orderId) {
        return runById("sp_delete_order", orderId, "Order");
    }

    public ArrayList<TableData> viewOrder(String id) {
        ArrayList<TableData> results = viewById("sp_list_orders", "sp_view_order", id, "Order");
        TableData first = results.get(0);
        if (first.columns.length != 20) {
            return results;
        }
        ArrayList<TableData> parts = new ArrayList<TableData>();
        parts.add(columnRange(first, 0, 4));
        parts.add(columnRange(first, 5, 13));
        parts.add(columnRange(first, 14, 19));
        return parts;
    }

    public ArrayList<TableData> listOrders() {
        return db.callProcedure("sp_list_orders", new String[] {});
    }

    public ArrayList<TableData> listOrdersBySession(String sessionId) {
        return listById("sp_list_orders_by_session", sessionId, "Session");
    }

    public ArrayList<TableData> listOrdersByItem(String itemId) {
        return listById("sp_list_orders_by_item", itemId, "Item");
    }

    public ArrayList<TableData> listOrdersByDate(String date) {
        return listByDate("sp_list_orders_by_date", date);
    }

    public ArrayList<TableData> monthlyRevenueReport(String year, String month) {
        if (!isWholeNumber(year) || !isWholeNumber(month)) {
            return errorResult("Month and year must be numbers.");
        }
        return db.callProcedure("sp_monthly_revenue_report", new String[] { year, month });
    }

    public ArrayList<TableData> usageReport(String year, String month) {
        if (!isWholeNumber(year) || !isWholeNumber(month)) {
            return errorResult("Month and year must be numbers.");
        }
        ArrayList<TableData> results = db.callProcedure("sp_pc_usage_report", new String[] { year, month });
        if (results.size() > 0 && results.get(0).columns.length > 1) {
            results.set(0, addRank(results.get(0)));
        }
        return results;
    }
}

class Choice {
    String id;
    String label;

    public Choice(String id, String label) {
        this.id = id;
        this.label = label;
    }

    public String toString() {
        return label;
    }
}

class CalendarDialog extends JDialog implements ActionListener {
    private LocalDate selected;
    private LocalDate result = null;
    private LocalDate shown;
    private boolean updating = false;
    private JComboBox<String> monthBox;
    private JComboBox<String> yearBox;
    private JButton previousButton = new JButton("<");
    private JButton nextButton = new JButton(">");
    private JButton todayButton = new JButton("Today");
    private JButton cancelButton = new JButton("Cancel");
    private JPanel dayPanel = new JPanel(new GridLayout(0, 7, 3, 3));

    public CalendarDialog(Window owner, LocalDate start) {
        super(owner, "Choose a date");
        setModal(true);
        if (start == null) {
            start = LocalDate.now();
        }
        selected = start;
        shown = start.withDayOfMonth(1);

        String[] months = { "January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December" };
        monthBox = new JComboBox<String>(months);

        String[] years = new String[201];
        for (int i = 0; i < years.length; i++) {
            years[i] = String.valueOf(1900 + i);
        }
        yearBox = new JComboBox<String>(years);

        previousButton.addActionListener(this);
        nextButton.addActionListener(this);
        todayButton.addActionListener(this);
        cancelButton.addActionListener(this);
        monthBox.addActionListener(this);
        yearBox.addActionListener(this);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        top.add(previousButton);
        top.add(monthBox);
        top.add(yearBox);
        top.add(nextButton);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));
        bottom.add(todayButton);
        bottom.add(cancelButton);

        dayPanel.setBorder(new EmptyBorder(5, 10, 5, 10));
        add(top, BorderLayout.NORTH);
        add(dayPanel, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        refresh();
        setResizable(false);
        pack();
        setLocationRelativeTo(owner);
    }

    private void refresh() {
        updating = true;
        monthBox.setSelectedIndex(shown.getMonthValue() - 1);
        yearBox.setSelectedItem(String.valueOf(shown.getYear()));
        updating = false;

        dayPanel.removeAll();
        String[] names = { "Su", "Mo", "Tu", "We", "Th", "Fr", "Sa" };
        for (int i = 0; i < names.length; i++) {
            dayPanel.add(new JLabel(names[i], SwingConstants.CENTER));
        }

        int offset = shown.getDayOfWeek().getValue() % 7;
        int cells = 0;
        for (int i = 0; i < offset; i++) {
            dayPanel.add(new JLabel(""));
            cells++;
        }

        LocalDate today = LocalDate.now();
        for (int day = 1; day <= shown.lengthOfMonth(); day++) {
            LocalDate date = shown.withDayOfMonth(day);
            JButton button = new JButton(String.valueOf(day));
            button.setMargin(new Insets(4, 6, 4, 6));
            button.setActionCommand(date.toString());
            button.addActionListener(this);
            if (date.equals(selected)) {
                button.setOpaque(true);
                button.setBackground(new Color(120, 170, 230));
                button.setFont(button.getFont().deriveFont(Font.BOLD));
            } else if (date.equals(today)) {
                button.setFont(button.getFont().deriveFont(Font.BOLD));
            }
            dayPanel.add(button);
            cells++;
        }

        while (cells < 42) {
            dayPanel.add(new JLabel(""));
            cells++;
        }
        dayPanel.revalidate();
        dayPanel.repaint();
    }

    public void actionPerformed(ActionEvent e) {
        if (updating) {
            return;
        }
        Object source = e.getSource();

        if (source == previousButton) {
            shown = shown.minusMonths(1);
            refresh();
        } else if (source == nextButton) {
            shown = shown.plusMonths(1);
            refresh();
        } else if (source == monthBox) {
            shown = shown.withMonth(monthBox.getSelectedIndex() + 1);
            refresh();
        } else if (source == yearBox) {
            shown = shown.withYear(Integer.parseInt(yearBox.getSelectedItem().toString()));
            refresh();
        } else if (source == todayButton) {
            result = LocalDate.now();
            dispose();
        } else if (source == cancelButton) {
            dispose();
        } else {
            result = LocalDate.parse(e.getActionCommand());
            dispose();
        }
    }

    public LocalDate getResult() {
        return result;
    }
}

class DatePicker extends JPanel implements ActionListener {
    private JTextField field = new JTextField(10);
    private JButton button = new JButton("Calendar");
    private LocalDate date;

    public DatePicker(LocalDate start) {
        super(new FlowLayout(FlowLayout.LEFT, 4, 0));
        field.setEditable(false);
        field.setHorizontalAlignment(JTextField.CENTER);
        button.addActionListener(this);
        add(field);
        add(button);
        setDate(start);
    }

    public void setDate(LocalDate newDate) {
        date = newDate;
        field.setText(getText());
    }

    public LocalDate getDate() {
        return date;
    }

    public String getText() {
        if (date == null) {
            return "";
        }
        return date.toString();
    }

    public void actionPerformed(ActionEvent e) {
        CalendarDialog dialog = new CalendarDialog(SwingUtilities.getWindowAncestor(this), date);
        dialog.setVisible(true);
        LocalDate picked = dialog.getResult();
        if (picked != null) {
            setDate(picked);
        }
    }
}

class FormDialog extends JDialog implements ActionListener {
    private JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
    private JButton saveButton = new JButton("Save");
    private JButton cancelButton = new JButton("Cancel");
    private ArrayList<JSpinner> spinners = new ArrayList<JSpinner>();
    private boolean saved = false;

    public FormDialog(Window owner, String title, String saveText) {
        super(owner, title);
        setModal(true);
        saveButton.setText(saveText);
        form.setBorder(new EmptyBorder(15, 15, 5, 15));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(saveButton);
        buttons.add(cancelButton);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        saveButton.addActionListener(this);
        cancelButton.addActionListener(this);
        getRootPane().setDefaultButton(saveButton);
        setResizable(false);
    }

    private void addRow(String label, Component component) {
        form.add(new JLabel(label + ":"));
        form.add(component);
    }

    public JTextField addText(String label, String value) {
        JTextField field = new JTextField(value, 18);
        addRow(label, field);
        return field;
    }

    public JTextField addReadOnly(String label, String value) {
        JTextField field = new JTextField(value, 18);
        field.setEditable(false);
        addRow(label, field);
        return field;
    }

    public JComboBox<String> addCombo(String label, String[] items) {
        JComboBox<String> box = new JComboBox<String>(items);
        addRow(label, box);
        return box;
    }

    public JComboBox<Choice> addChoiceCombo(String label, ArrayList<Choice> choices) {
        JComboBox<Choice> box = new JComboBox<Choice>(choices.toArray(new Choice[0]));
        addRow(label, box);
        return box;
    }

    public DatePicker addDate(String label, LocalDate date) {
        DatePicker picker = new DatePicker(date);
        addRow(label, picker);
        return picker;
    }

    public JSpinner addMoney(String label, double value) {
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(value, 0.0, 1000000.0, 1.0));
        spinner.setEditor(new JSpinner.NumberEditor(spinner, "0.00"));
        spinners.add(spinner);
        addRow(label, spinner);
        return spinner;
    }

    public JSpinner addWhole(String label, int value, int min, int max) {
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(value, min, max, 1));
        spinners.add(spinner);
        addRow(label, spinner);
        return spinner;
    }

    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == cancelButton) {
            dispose();
        } else if (source == saveButton) {
            for (int i = 0; i < spinners.size(); i++) {
                try {
                    spinners.get(i).commitEdit();
                } catch (ParseException ex) {
                }
            }
            saved = true;
            dispose();
        }
    }

    public boolean showDialog() {
        saved = false;
        pack();
        setLocationRelativeTo(getOwner());
        setVisible(true);
        return saved;
    }
}

class ResultView extends JPanel {
    private JTable firstTable = null;
    private TableData firstData = null;

    public ResultView() {
        setLayout(new GridLayout(0, 1));
    }

    private boolean isWholeNumber(String text) {
        try {
            int number = Integer.parseInt(text.trim());
            if (number < 0) {
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public void showResults(ArrayList<TableData> results, String[] titles) {
        removeAll();
        firstTable = null;
        firstData = null;
        for (int i = 0; i < results.size(); i++) {
            TableData data = results.get(i);
            DefaultTableModel model = new DefaultTableModel(data.columns, 0);
            for (int r = 0; r < data.rows.size(); r++) {
                model.addRow(data.rows.get(r));
            }
            JTable table = new JTable(model);
            table.setDefaultEditor(Object.class, null);
            table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

            if (i == 0) {
                firstTable = table;
                firstData = data;
            }

            JPanel box = new JPanel(new BorderLayout());
            if (i < titles.length) {
                box.add(new JLabel(titles[i]), BorderLayout.NORTH);
            }
            box.add(new JScrollPane(table), BorderLayout.CENTER);
            add(box);
        }
        revalidate();
        repaint();
    }

    public String[] getSelectedRow() {
        if (firstTable == null) {
            return null;
        }
        int index = firstTable.getSelectedRow();
        if (index < 0 || index >= firstData.rows.size()) {
            return null;
        }
        return firstData.rows.get(index);
    }

    public String getSelectedId() {
        String[] row = getSelectedRow();
        if (row == null || row.length == 0) {
            return "";
        }
        if (!isWholeNumber(row[0])) {
            return "";
        }
        return row[0];
    }

    public String getSelectedValue(String columnName) {
        String[] row = getSelectedRow();
        if (row == null) {
            return "";
        }
        for (int i = 0; i < firstData.columns.length; i++) {
            if (firstData.columns[i].toLowerCase().indexOf(columnName.toLowerCase()) >= 0) {
                return row[i];
            }
        }
        return "";
    }
}

class BasePanel extends JPanel implements ActionListener {
    CafeLogic logic;
    ResultView resultView = new ResultView();
    JPanel actions = new JPanel(new GridLayout(0, 1));
    JComboBox<String> searchBox;
    JTextField searchField;
    JButton searchButton;

    public BasePanel(CafeLogic logic) {
        this.logic = logic;
        setLayout(new BorderLayout());
    }

    void onShow() {
    }

    Window getWindow() {
        return SwingUtilities.getWindowAncestor(this);
    }

    JPanel newRow() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(row);
        return row;
    }

    JButton makeButton(JPanel row, String text) {
        JButton button = new JButton(text);
        button.addActionListener(this);
        row.add(button);
        return button;
    }

    JComboBox<String> makeMonthBox() {
        String[] months = new String[12];
        for (int i = 0; i < 12; i++) {
            months[i] = String.valueOf(i + 1);
        }
        return new JComboBox<String>(months);
    }

    JComboBox<String> makeYearBox() {
        String[] years = new String[7];
        for (int i = 0; i < 7; i++) {
            years[i] = String.valueOf(2024 + i);
        }
        JComboBox<String> box = new JComboBox<String>(years);
        box.setSelectedItem("2026");
        return box;
    }

    ArrayList<Choice> makeChoices(ArrayList<TableData> results, int labelColumns, boolean openOnly) {
        ArrayList<Choice> choices = new ArrayList<Choice>();
        if (results.size() == 0) {
            return choices;
        }
        TableData table = results.get(0);

        int endColumn = -1;
        if (openOnly) {
            for (int i = 0; i < table.columns.length; i++) {
                if (endColumn < 0 && table.columns[i].toLowerCase().indexOf("end") >= 0) {
                    endColumn = i;
                }
            }
        }

        for (int r = 0; r < table.rows.size(); r++) {
            String[] row = table.rows.get(r);
            boolean include = true;
            if (row.length == 0 || !logic.isWholeNumber(row[0])) {
                include = false;
            } else if (endColumn >= 0 && row[endColumn].length() > 0) {
                include = false;
            }
            if (include) {
                String label = row[0];
                for (int i = 1; i < row.length && i < labelColumns; i++) {
                    label = label + " - " + row[i];
                }
                choices.add(new Choice(row[0], label));
            }
        }
        return choices;
    }

    JComboBox<Choice> makeChoiceBox(ArrayList<Choice> choices) {
        return new JComboBox<Choice>(choices.toArray(new Choice[0]));
    }

    void reloadChoiceBox(JComboBox<Choice> box, ArrayList<Choice> choices) {
        String keep = selectedChoiceId(box);
        box.removeAllItems();
        for (int i = 0; i < choices.size(); i++) {
            box.addItem(choices.get(i));
            if (choices.get(i).id.equals(keep)) {
                box.setSelectedIndex(i);
            }
        }
    }

    String selectedChoiceId(JComboBox<Choice> box) {
        Object selected = box.getSelectedItem();
        if (selected == null) {
            return "";
        }
        return ((Choice) selected).id;
    }

    int wholeValue(JSpinner spinner) {
        Number number = (Number) spinner.getValue();
        return number.intValue();
    }

    String moneyText(JSpinner spinner) {
        Number number = (Number) spinner.getValue();
        double rounded = Math.round(number.doubleValue() * 100) / 100.0;
        return String.valueOf(rounded);
    }

    String requireSelection(String what) {
        String id = resultView.getSelectedId();
        if (id.length() == 0) {
            showMessage("Please click a " + what + " in the table first.");
        }
        return id;
    }

    String[] firstRow(ArrayList<TableData> results, int columnCount) {
        if (results.size() == 0) {
            return null;
        }
        TableData first = results.get(0);
        if (first.columns.length != columnCount || first.rows.size() == 0) {
            return null;
        }
        return first.rows.get(0);
    }

    LocalDate parseDate(String text) {
        try {
            if (text.length() >= 10) {
                return LocalDate.parse(text.substring(0, 10));
            }
        } catch (DateTimeParseException e) {
        }
        return LocalDate.now();
    }

    boolean confirm(String text) {
        int answer = JOptionPane.showConfirmDialog(this, text, "Please confirm", JOptionPane.YES_NO_OPTION);
        return answer == JOptionPane.YES_OPTION;
    }

    String askForId(String what) {
        String message = "Enter the " + what + " ID:";
        while (true) {
            String text = JOptionPane.showInputDialog(this, message, "View " + what, JOptionPane.QUESTION_MESSAGE);
            if (text == null) {
                return "";
            }
            text = text.trim();
            if (logic.isWholeNumber(text)) {
                return text;
            }
            message = "Please enter a whole number.\nEnter the " + what + " ID:";
        }
    }

    void showDetails(String title, ArrayList<TableData> results, String[] titles) {
        if (results.size() > 0) {
            TableData first = results.get(0);
            if (first.columns.length == 1 && first.columns[0].equals("result") && first.rows.size() > 0) {
                showMessage(first.rows.get(0)[0]);
                return;
            }
        }
        JDialog dialog = new JDialog(getWindow(), title);
        ResultView view = new ResultView();
        view.showResults(results, titles);
        dialog.add(view);
        dialog.setSize(900, 520);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    void addSearchRow(String[] keys) {
        JPanel row = newRow();
        searchBox = new JComboBox<String>(keys);
        searchField = new JTextField(15);
        searchField.addActionListener(this);
        row.add(new JLabel("Search by:"));
        row.add(searchBox);
        row.add(searchField);
        searchButton = makeButton(row, "Search");
    }

    boolean isSearch(Object source) {
        return source == searchButton || source == searchField;
    }

    void showSearch(ArrayList<TableData> results, String[] titles) {
        if (results.size() > 0) {
            TableData first = results.get(0);
            if (first.columns.length == 1 && first.columns[0].equals("result") && first.rows.size() > 0) {
                showMessage(first.rows.get(0)[0]);
                return;
            }
        }
        resultView.showResults(results, titles);
    }

    void finishLayout() {
        add(actions, BorderLayout.NORTH);
        add(resultView, BorderLayout.CENTER);
    }

    void showMessage(String text) {
        JOptionPane.showMessageDialog(this, text);
    }

    public void actionPerformed(ActionEvent e) {
    }
}

class CustomerPanel extends BasePanel {
    JComboBox<String> activeBox;
    JComboBox<String> monthBox;
    JComboBox<String> yearBox;
    DatePicker sessionDatePicker;
    JButton addButton;
    JButton updateButton;
    JButton deleteButton;
    JButton viewButton;
    JButton listButton;
    JButton activeFilterButton;
    JButton membershipFilterButton;
    JButton sessionDateFilterButton;
    String[] listTitles = { "Customers" };
    String[] viewTitles = { "Customer", "Gaming Sessions", "Food and Drink Orders" };

    public CustomerPanel(CafeLogic logic) {
        super(logic);

        JPanel row1 = newRow();
        addButton = makeButton(row1, "Add Customer");
        updateButton = makeButton(row1, "Update Selected");
        deleteButton = makeButton(row1, "Delete Selected");
        viewButton = makeButton(row1, "View by ID");
        listButton = makeButton(row1, "List All");

        addSearchRow(new String[] { "ID", "Username" });

        JPanel row2 = newRow();
        activeBox = new JComboBox<String>(new String[] { "Active", "Inactive" });
        row2.add(new JLabel("Status:"));
        row2.add(activeBox);
        activeFilterButton = makeButton(row2, "Filter by Status");

        JPanel row3 = newRow();
        monthBox = makeMonthBox();
        yearBox = makeYearBox();
        row3.add(new JLabel("Month:"));
        row3.add(monthBox);
        row3.add(new JLabel("Year:"));
        row3.add(yearBox);
        membershipFilterButton = makeButton(row3, "Filter by Membership Month and Year");

        JPanel row4 = newRow();
        sessionDatePicker = new DatePicker(LocalDate.now());
        row4.add(new JLabel("Session Date:"));
        row4.add(sessionDatePicker);
        sessionDateFilterButton = makeButton(row4, "Filter by Session Date");

        finishLayout();
        refreshList();
    }

    void onShow() {
        refreshList();
    }

    void refreshList() {
        resultView.showResults(logic.listCustomers(), listTitles);
    }

    void addCustomer() {
        FormDialog dialog = new FormDialog(getWindow(), "Add Customer", "Create Account");
        JTextField username = dialog.addText("Username", "");
        JTextField lastName = dialog.addText("Last Name", "");
        JTextField firstName = dialog.addText("First Name", "");
        JTextField email = dialog.addText("Email", "");
        JTextField contact = dialog.addText("Contact Number", "");
        DatePicker start = dialog.addDate("Membership Start", LocalDate.now());

        boolean done = false;
        while (!done) {
            if (!dialog.showDialog()) {
                return;
            }
            String error = logic.checkCustomer(username.getText(), lastName.getText(), firstName.getText(), email.getText(), contact.getText());
            if (error.length() == 0) {
                done = true;
            } else {
                showMessage(error);
            }
        }
        showMessage(logic.addCustomer(username.getText(), lastName.getText(), firstName.getText(), email.getText(), contact.getText(), start.getText()));
        refreshList();
    }

    void updateCustomer() {
        String id = requireSelection("customer");
        if (id.length() == 0) {
            return;
        }
        String[] row = firstRow(logic.viewCustomer(id), 8);
        if (row == null) {
            showMessage("Could not load the details of customer " + id + ".");
            return;
        }

        FormDialog dialog = new FormDialog(getWindow(), "Update Customer", "Save Changes");
        dialog.addReadOnly("Customer ID", row[0]);
        JTextField username = dialog.addText("Username", row[1]);
        JTextField lastName = dialog.addText("Last Name", row[2]);
        JTextField firstName = dialog.addText("First Name", row[3]);
        JTextField email = dialog.addText("Email", row[4]);
        JTextField contact = dialog.addText("Contact Number", row[5]);
        DatePicker start = dialog.addDate("Membership Start", parseDate(row[6]));
        JComboBox<String> status = dialog.addCombo("Status", new String[] { "Active", "Inactive" });
        if (row[7].equals("1")) {
            status.setSelectedIndex(0);
        } else {
            status.setSelectedIndex(1);
        }

        boolean done = false;
        while (!done) {
            if (!dialog.showDialog()) {
                return;
            }
            String error = logic.checkCustomer(username.getText(), lastName.getText(), firstName.getText(), email.getText(), contact.getText());
            if (error.length() == 0) {
                done = true;
            } else {
                showMessage(error);
            }
        }
        String active = "0";
        if (status.getSelectedIndex() == 0) {
            active = "1";
        }
        showMessage(logic.updateCustomer(id, username.getText(), lastName.getText(), firstName.getText(), email.getText(), contact.getText(), start.getText(), active));
        refreshList();
    }

    String getActiveValue() {
        if (activeBox.getSelectedIndex() == 0) {
            return "1";
        }
        return "0";
    }

    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source == addButton) {
            addCustomer();
        } else if (source == updateButton) {
            updateCustomer();
        } else if (source == deleteButton) {
            String id = requireSelection("customer");
            if (id.length() > 0 && confirm("Delete customer " + id + "?")) {
                showMessage(logic.deleteCustomer(id));
                refreshList();
            }
        } else if (source == viewButton) {
            String id = askForId("customer");
            if (id.length() > 0) {
                showDetails("Customer Details", logic.viewCustomer(id), viewTitles);
            }
        } else if (source == listButton) {
            refreshList();
        } else if (isSearch(source)) {
            if (searchBox.getSelectedIndex() == 0) {
                showSearch(logic.searchCustomerById(searchField.getText()), listTitles);
            } else {
                showSearch(logic.searchCustomerByUsername(searchField.getText()), listTitles);
            }
        } else if (source == activeFilterButton) {
            resultView.showResults(logic.listCustomersByActive(getActiveValue()), listTitles);
        } else if (source == membershipFilterButton) {
            String month = monthBox.getSelectedItem().toString();
            String year = yearBox.getSelectedItem().toString();
            resultView.showResults(logic.listCustomersByMembership(month, year), listTitles);
        } else if (source == sessionDateFilterButton) {
            resultView.showResults(logic.listCustomersBySessionDate(sessionDatePicker.getText()), listTitles);
        }
    }
}

class StationPanel extends BasePanel {
    JComboBox<String> tierFilterBox;
    JComboBox<String> statusFilterBox;
    JButton addButton;
    JButton updateButton;
    JButton deleteButton;
    JButton viewButton;
    JButton listButton;
    JButton tierFilterButton;
    JButton statusFilterButton;
    String[] tiers = { "Entry", "VIP", "Esports" };
    String[] listTitles = { "PC Stations" };
    String[] viewTitles = { "PC Station", "Session History" };

    public StationPanel(CafeLogic logic) {
        super(logic);

        JPanel row1 = newRow();
        addButton = makeButton(row1, "Add Station");
        updateButton = makeButton(row1, "Update Selected");
        deleteButton = makeButton(row1, "Delete Selected");
        viewButton = makeButton(row1, "View by ID");
        listButton = makeButton(row1, "List All");

        addSearchRow(new String[] { "ID" });

        JPanel row2 = newRow();
        tierFilterBox = new JComboBox<String>(tiers);
        row2.add(new JLabel("PC Tier:"));
        row2.add(tierFilterBox);
        tierFilterButton = makeButton(row2, "Filter by PC Tier");

        JPanel row3 = newRow();
        statusFilterBox = new JComboBox<String>(new String[] { "Available", "In Use", "Under Maintenance", "Retired" });
        row3.add(new JLabel("Status:"));
        row3.add(statusFilterBox);
        statusFilterButton = makeButton(row3, "Filter by Status");

        finishLayout();
        refreshList();
    }

    void onShow() {
        refreshList();
    }

    void refreshList() {
        resultView.showResults(logic.listStations(), listTitles);
    }

    void addStation() {
        FormDialog dialog = new FormDialog(getWindow(), "Add PC Station", "Add Station");
        JComboBox<String> tier = dialog.addCombo("PC Tier", tiers);
        if (!dialog.showDialog()) {
            return;
        }
        showMessage(logic.addStation(tier.getSelectedItem().toString()));
        refreshList();
    }

    void updateStation() {
        String id = requireSelection("station");
        if (id.length() == 0) {
            return;
        }
        String[] row = firstRow(logic.viewStation(id), 3);
        if (row == null) {
            showMessage("Could not load the details of station " + id + ".");
            return;
        }
        if (row[2].equals("In Use")) {
            showMessage("A station that is In Use cannot be edited.");
            return;
        }

        FormDialog dialog = new FormDialog(getWindow(), "Update PC Station", "Save Changes");
        dialog.addReadOnly("Station ID", row[0]);
        JComboBox<String> tier = dialog.addCombo("PC Tier", tiers);
        JComboBox<String> status = dialog.addCombo("Status", new String[] { "Available", "Under Maintenance", "Retired" });
        tier.setSelectedItem(row[1]);
        status.setSelectedItem(row[2]);

        if (!dialog.showDialog()) {
            return;
        }
        showMessage(logic.updateStation(id, tier.getSelectedItem().toString(), status.getSelectedItem().toString()));
        refreshList();
    }

    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source == addButton) {
            addStation();
        } else if (source == updateButton) {
            updateStation();
        } else if (source == deleteButton) {
            String id = requireSelection("station");
            if (id.length() > 0 && confirm("Delete station " + id + "?")) {
                showMessage(logic.deleteStation(id));
                refreshList();
            }
        } else if (source == viewButton) {
            String id = askForId("station");
            if (id.length() > 0) {
                showDetails("PC Station Details", logic.viewStation(id), viewTitles);
            }
        } else if (source == listButton) {
            refreshList();
        } else if (isSearch(source)) {
            showSearch(logic.searchStationById(searchField.getText()), listTitles);
        } else if (source == tierFilterButton) {
            resultView.showResults(logic.listStationsByTier(tierFilterBox.getSelectedItem().toString()), listTitles);
        } else if (source == statusFilterButton) {
            resultView.showResults(logic.listStationsByStatus(statusFilterBox.getSelectedItem().toString()), listTitles);
        }
    }
}

class SessionPanel extends BasePanel {
    JComboBox<String> paymentBox;
    JComboBox<String> tierBox;
    JComboBox<Choice> customerFilterBox;
    DatePicker datePicker;
    JButton checkInButton;
    JButton checkOutButton;
    JButton deleteButton;
    JButton viewButton;
    JButton listButton;
    JButton paymentUpdateButton;
    JButton paymentFilterButton;
    JButton tierFilterButton;
    JButton dateFilterButton;
    JButton customerFilterButton;
    String[] listTitles = { "Gaming Sessions" };
    String[] viewTitles = { "Gaming Session", "Food and Drink Orders" };

    public SessionPanel(CafeLogic logic) {
        super(logic);

        JPanel row1 = newRow();
        checkInButton = makeButton(row1, "Check-in");
        checkOutButton = makeButton(row1, "Check-out Selected");
        deleteButton = makeButton(row1, "Delete Selected");
        viewButton = makeButton(row1, "View by ID");
        listButton = makeButton(row1, "List All");

        addSearchRow(new String[] { "ID" });

        JPanel row2 = newRow();
        paymentBox = new JComboBox<String>(new String[] { "Unpaid", "Paid" });
        row2.add(new JLabel("Payment Status:"));
        row2.add(paymentBox);
        paymentUpdateButton = makeButton(row2, "Update Payment Status");
        paymentFilterButton = makeButton(row2, "Filter by Payment Status");

        JPanel row3 = newRow();
        tierBox = new JComboBox<String>(new String[] { "Entry", "VIP", "Esports" });
        row3.add(new JLabel("PC Tier:"));
        row3.add(tierBox);
        tierFilterButton = makeButton(row3, "Filter by PC Tier");

        JPanel row4 = newRow();
        datePicker = new DatePicker(LocalDate.now());
        row4.add(new JLabel("Session Date:"));
        row4.add(datePicker);
        dateFilterButton = makeButton(row4, "Filter by Session Date");

        JPanel row5 = newRow();
        customerFilterBox = makeChoiceBox(makeChoices(logic.listCustomers(), 3, false));
        row5.add(new JLabel("Customer:"));
        row5.add(customerFilterBox);
        customerFilterButton = makeButton(row5, "Filter by Customer");

        finishLayout();
        refreshList();
    }

    void onShow() {
        reloadChoiceBox(customerFilterBox, makeChoices(logic.listCustomers(), 3, false));
        refreshList();
    }

    void refreshList() {
        resultView.showResults(logic.listSessions(), listTitles);
    }

    void checkIn() {
        ArrayList<Choice> activeCustomers = makeChoices(logic.listCustomersByActive("1"), 3, false);
        ArrayList<Choice> customers = new ArrayList<Choice>();
        for (int i = 0; i < activeCustomers.size(); i++) {
            if (!logic.hasOpenSession(activeCustomers.get(i).id)) {
                customers.add(activeCustomers.get(i));
            }
        }
        ArrayList<Choice> stations = makeChoices(logic.listStationsByStatus("Available"), 3, false);
        if (customers.size() == 0) {
            showMessage("There are no active customers without an open session to check in.");
            return;
        }
        if (stations.size() == 0) {
            showMessage("There are no available PC stations.");
            return;
        }

        FormDialog dialog = new FormDialog(getWindow(), "Check-in", "Check In");
        JComboBox<Choice> customerBox = dialog.addChoiceCombo("Customer", customers);
        JComboBox<Choice> stationBox = dialog.addChoiceCombo("PC Station", stations);
        if (!dialog.showDialog()) {
            return;
        }
        showMessage(logic.checkIn(selectedChoiceId(customerBox), selectedChoiceId(stationBox)));
        refreshList();
    }

    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source == checkInButton) {
            checkIn();
        } else if (source == checkOutButton) {
            String id = requireSelection("session");
            if (id.length() > 0) {
                showMessage(logic.checkOut(id));
                refreshList();
            }
        } else if (source == deleteButton) {
            String id = requireSelection("session");
            if (id.length() > 0 && confirm("Delete session " + id + "?")) {
                showMessage(logic.deleteSession(id));
                refreshList();
            }
        } else if (source == viewButton) {
            String id = askForId("session");
            if (id.length() > 0) {
                showDetails("Session Details", logic.viewSession(id), viewTitles);
            }
        } else if (source == listButton) {
            refreshList();
        } else if (isSearch(source)) {
            showSearch(logic.searchSessionById(searchField.getText()), listTitles);
        } else if (source == paymentUpdateButton) {
            String id = requireSelection("session");
            if (id.length() > 0) {
                showMessage(logic.updatePaymentStatus(id, paymentBox.getSelectedItem().toString()));
                refreshList();
            }
        } else if (source == paymentFilterButton) {
            resultView.showResults(logic.listSessionsByPayment(paymentBox.getSelectedItem().toString()), listTitles);
        } else if (source == tierFilterButton) {
            resultView.showResults(logic.listSessionsByTier(tierBox.getSelectedItem().toString()), listTitles);
        } else if (source == dateFilterButton) {
            resultView.showResults(logic.listSessionsByDate(datePicker.getText()), listTitles);
        } else if (source == customerFilterButton) {
            String customerId = selectedChoiceId(customerFilterBox);
            if (customerId.length() == 0) {
                showMessage("There are no customers to choose from.");
            } else {
                resultView.showResults(logic.listSessionsByCustomer(customerId), listTitles);
            }
        }
    }
}

class MenuItemPanel extends BasePanel {
    JComboBox<String> categoryFilterBox;
    JSpinner lowStockSpinner;
    JButton addButton;
    JButton updateButton;
    JButton deleteButton;
    JButton viewButton;
    JButton listButton;
    JButton categoryFilterButton;
    JButton discontinuedFilterButton;
    JButton lowStockFilterButton;
    String[] categories = { "Drinks", "Snacks", "Meals" };
    String[] listTitles = { "Menu Items" };
    String[] viewTitles = { "Menu Item", "Orders Containing This Item" };

    public MenuItemPanel(CafeLogic logic) {
        super(logic);

        JPanel row1 = newRow();
        addButton = makeButton(row1, "Add Item");
        updateButton = makeButton(row1, "Update Selected");
        deleteButton = makeButton(row1, "Delete Selected");
        viewButton = makeButton(row1, "View by ID");
        listButton = makeButton(row1, "List All");

        addSearchRow(new String[] { "ID" });

        JPanel row2 = newRow();
        categoryFilterBox = new JComboBox<String>(categories);
        row2.add(new JLabel("Category:"));
        row2.add(categoryFilterBox);
        categoryFilterButton = makeButton(row2, "Filter by Category");
        discontinuedFilterButton = makeButton(row2, "Show Discontinued Items");

        JPanel row3 = newRow();
        lowStockSpinner = new JSpinner(new SpinnerNumberModel(10, 0, 100000, 1));
        row3.add(new JLabel("Stock below:"));
        row3.add(lowStockSpinner);
        lowStockFilterButton = makeButton(row3, "Filter by Low Stock");

        finishLayout();
        refreshList();
    }

    void onShow() {
        refreshList();
    }

    void refreshList() {
        resultView.showResults(logic.listMenuItems(), listTitles);
    }

    void addItem() {
        FormDialog dialog = new FormDialog(getWindow(), "Add Menu Item", "Add Item");
        JTextField name = dialog.addText("Item Name", "");
        JComboBox<String> category = dialog.addCombo("Category", categories);
        JSpinner price = dialog.addMoney("Unit Price (PHP)", 0.0);
        JSpinner stock = dialog.addWhole("Quantity in Stock", 0, 0, 100000);

        boolean done = false;
        while (!done) {
            if (!dialog.showDialog()) {
                return;
            }
            String error = logic.checkMenuItem(name.getText());
            if (error.length() == 0) {
                done = true;
            } else {
                showMessage(error);
            }
        }
        showMessage(logic.addMenuItem(name.getText(), category.getSelectedItem().toString(), moneyText(price), String.valueOf(wholeValue(stock))));
        refreshList();
    }

    void updateItem() {
        String id = requireSelection("menu item");
        if (id.length() == 0) {
            return;
        }
        String[] row = firstRow(logic.viewMenuItem(id), 6);
        if (row == null) {
            showMessage("Could not load the details of item " + id + ".");
            return;
        }

        double oldPrice = 0.0;
        int oldStock = 0;
        try {
            oldPrice = Double.parseDouble(row[3]);
            oldStock = Integer.parseInt(row[4]);
        } catch (NumberFormatException ex) {
        }

        FormDialog dialog = new FormDialog(getWindow(), "Update Menu Item", "Save Changes");
        dialog.addReadOnly("Item ID", row[0]);
        JTextField name = dialog.addText("Item Name", row[1]);
        JComboBox<String> category = dialog.addCombo("Category", categories);
        category.setSelectedItem(row[2]);
        JSpinner price = dialog.addMoney("Unit Price (PHP)", oldPrice);
        JSpinner stock = dialog.addWhole("Quantity in Stock", oldStock, 0, 100000);
        JComboBox<String> discontinued = dialog.addCombo("Discontinued", new String[] { "No", "Yes" });
        if (row[5].equals("1")) {
            discontinued.setSelectedIndex(1);
        }

        boolean done = false;
        while (!done) {
            if (!dialog.showDialog()) {
                return;
            }
            String error = logic.checkMenuItem(name.getText());
            if (error.length() == 0) {
                done = true;
            } else {
                showMessage(error);
            }
        }
        String discontinuedValue = "0";
        if (discontinued.getSelectedIndex() == 1) {
            discontinuedValue = "1";
        }
        showMessage(logic.updateMenuItem(id, name.getText(), category.getSelectedItem().toString(), moneyText(price), String.valueOf(wholeValue(stock)), discontinuedValue));
        refreshList();
    }

    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source == addButton) {
            addItem();
        } else if (source == updateButton) {
            updateItem();
        } else if (source == deleteButton) {
            String id = requireSelection("menu item");
            if (id.length() > 0 && confirm("Delete item " + id + "?")) {
                showMessage(logic.deleteMenuItem(id));
                refreshList();
            }
        } else if (source == viewButton) {
            String id = askForId("menu item");
            if (id.length() > 0) {
                showDetails("Menu Item Details", logic.viewMenuItem(id), viewTitles);
            }
        } else if (source == listButton) {
            refreshList();
        } else if (isSearch(source)) {
            showSearch(logic.searchMenuItemById(searchField.getText()), listTitles);
        } else if (source == categoryFilterButton) {
            resultView.showResults(logic.listMenuItemsByCategory(categoryFilterBox.getSelectedItem().toString()), listTitles);
        } else if (source == discontinuedFilterButton) {
            resultView.showResults(logic.listDiscontinuedMenuItems(), listTitles);
        } else if (source == lowStockFilterButton) {
            resultView.showResults(logic.listMenuItemsLowStock(String.valueOf(wholeValue(lowStockSpinner))), listTitles);
        }
    }
}

class OrderPanel extends BasePanel {
    JComboBox<Choice> sessionFilterBox;
    JComboBox<Choice> itemFilterBox;
    DatePicker datePicker;
    JButton addButton;
    JButton updateButton;
    JButton deleteButton;
    JButton viewButton;
    JButton listButton;
    JButton sessionFilterButton;
    JButton itemFilterButton;
    JButton dateFilterButton;
    String[] listTitles = { "Item Orders" };
    String[] viewTitles = { "Order Details", "Gaming Session", "Menu Item" };

    public OrderPanel(CafeLogic logic) {
        super(logic);

        JPanel row1 = newRow();
        addButton = makeButton(row1, "Add Order");
        updateButton = makeButton(row1, "Update Quantity");
        deleteButton = makeButton(row1, "Cancel Selected Order");
        viewButton = makeButton(row1, "View by ID");
        listButton = makeButton(row1, "List All");

        addSearchRow(new String[] { "ID" });

        JPanel row2 = newRow();
        sessionFilterBox = makeChoiceBox(makeChoices(logic.listSessions(), 4, false));
        row2.add(new JLabel("Session:"));
        row2.add(sessionFilterBox);
        sessionFilterButton = makeButton(row2, "Filter by Session");

        JPanel row3 = newRow();
        itemFilterBox = makeChoiceBox(makeChoices(logic.listMenuItems(), 3, false));
        row3.add(new JLabel("Menu Item:"));
        row3.add(itemFilterBox);
        itemFilterButton = makeButton(row3, "Filter by Menu Item");

        JPanel row4 = newRow();
        datePicker = new DatePicker(LocalDate.now());
        row4.add(new JLabel("Order Date:"));
        row4.add(datePicker);
        dateFilterButton = makeButton(row4, "Filter by Order Date");

        finishLayout();
        refreshList();
    }

    void onShow() {
        reloadChoiceBox(sessionFilterBox, makeChoices(logic.listSessions(), 4, false));
        reloadChoiceBox(itemFilterBox, makeChoices(logic.listMenuItems(), 3, false));
        refreshList();
    }

    void refreshList() {
        resultView.showResults(logic.listOrders(), listTitles);
    }

    void addOrder() {
        ArrayList<Choice> sessions = makeChoices(logic.listSessions(), 4, true);
        ArrayList<Choice> items = makeChoices(logic.listMenuItems(), 5, false);
        if (sessions.size() == 0) {
            showMessage("There are no open gaming sessions to add an order to.");
            return;
        }
        if (items.size() == 0) {
            showMessage("There are no menu items.");
            return;
        }

        FormDialog dialog = new FormDialog(getWindow(), "Add Order", "Add Order");
        JComboBox<Choice> sessionBox = dialog.addChoiceCombo("Gaming Session", sessions);
        JComboBox<Choice> itemBox = dialog.addChoiceCombo("Menu Item", items);
        JSpinner quantity = dialog.addWhole("Quantity", 1, 1, 1000);
        if (!dialog.showDialog()) {
            return;
        }
        showMessage(logic.addOrder(selectedChoiceId(sessionBox), selectedChoiceId(itemBox), String.valueOf(wholeValue(quantity))));
        refreshList();
    }

    void updateOrder() {
        String id = requireSelection("order");
        if (id.length() == 0) {
            return;
        }
        int current = 1;
        try {
            current = Integer.parseInt(resultView.getSelectedValue("quantity"));
        } catch (NumberFormatException ex) {
        }
        if (current < 1) {
            current = 1;
        }

        FormDialog dialog = new FormDialog(getWindow(), "Update Order Quantity", "Save Changes");
        dialog.addReadOnly("Order ID", id);
        JSpinner quantity = dialog.addWhole("Quantity", current, 1, 1000);
        if (!dialog.showDialog()) {
            return;
        }
        showMessage(logic.updateOrderQuantity(id, String.valueOf(wholeValue(quantity))));
        refreshList();
    }

    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source == addButton) {
            addOrder();
        } else if (source == updateButton) {
            updateOrder();
        } else if (source == deleteButton) {
            String id = requireSelection("order");
            if (id.length() > 0 && confirm("Cancel order " + id + "?")) {
                showMessage(logic.deleteOrder(id));
                refreshList();
            }
        } else if (source == viewButton) {
            String id = askForId("order");
            if (id.length() > 0) {
                showDetails("Order Details", logic.viewOrder(id), viewTitles);
            }
        } else if (source == listButton) {
            refreshList();
        } else if (isSearch(source)) {
            showSearch(logic.searchOrderById(searchField.getText()), listTitles);
        } else if (source == sessionFilterButton) {
            String sessionId = selectedChoiceId(sessionFilterBox);
            if (sessionId.length() == 0) {
                showMessage("There are no sessions to choose from.");
            } else {
                resultView.showResults(logic.listOrdersBySession(sessionId), listTitles);
            }
        } else if (source == itemFilterButton) {
            String itemId = selectedChoiceId(itemFilterBox);
            if (itemId.length() == 0) {
                showMessage("There are no menu items to choose from.");
            } else {
                resultView.showResults(logic.listOrdersByItem(itemId), listTitles);
            }
        } else if (source == dateFilterButton) {
            resultView.showResults(logic.listOrdersByDate(datePicker.getText()), listTitles);
        }
    }
}

class ReportPanel extends BasePanel {
    JComboBox<String> monthBox;
    JComboBox<String> yearBox;
    JButton revenueButton;
    JButton usageButton;
    String[] revenueTitles = { "Session Revenue per PC Tier", "Food and Drink Sales per Category", "Monthly Totals" };
    String[] usageTitles = { "Usage per PC Station (Most to Least Used)", "Breakdown by PC Tier" };

    public ReportPanel(CafeLogic logic) {
        super(logic);

        JPanel row1 = newRow();
        monthBox = makeMonthBox();
        yearBox = makeYearBox();
        monthBox.setSelectedItem("10");
        row1.add(new JLabel("Month:"));
        row1.add(monthBox);
        row1.add(new JLabel("Year:"));
        row1.add(yearBox);

        JPanel row2 = newRow();
        revenueButton = makeButton(row2, "Generate Monthly Revenue Report");
        usageButton = makeButton(row2, "Generate PC Station Usage Report");

        finishLayout();
    }

    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        String month = monthBox.getSelectedItem().toString();
        String year = yearBox.getSelectedItem().toString();

        if (source == revenueButton) {
            resultView.showResults(logic.monthlyRevenueReport(year, month), revenueTitles);
        } else if (source == usageButton) {
            resultView.showResults(logic.usageReport(year, month), usageTitles);
        }
    }
}

public class CafeApp extends JFrame implements ChangeListener {
    private JTabbedPane tabs = new JTabbedPane();
    private BasePanel[] panels = new BasePanel[6];

    public CafeApp(CafeLogic logic) {
        super("PC Gaming Cafe Management System");

        String[] names = { "Customers", "PC Stations", "Gaming Sessions", "Menu Items", "Item Orders", "Reports" };
        panels[0] = new CustomerPanel(logic);
        panels[1] = new StationPanel(logic);
        panels[2] = new SessionPanel(logic);
        panels[3] = new MenuItemPanel(logic);
        panels[4] = new OrderPanel(logic);
        panels[5] = new ReportPanel(logic);

        for (int i = 0; i < panels.length; i++) {
            tabs.addTab(names[i], panels[i]);
        }
        tabs.addChangeListener(this);

        add(tabs);
        setSize(1150, 780);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    public void stateChanged(ChangeEvent e) {
        int index = tabs.getSelectedIndex();
        if (index >= 0 && index < panels.length) {
            panels[index].onShow();
        }
    }

    public static void main(String[] args) {
        Database db = new Database();
        String error = db.connect();

        if (error.length() > 0) {
            JOptionPane.showMessageDialog(null, "Cannot connect to the database: " + error);
            return;
        }

        CafeLogic logic = new CafeLogic(db);
        CafeApp app = new CafeApp(logic);
        app.setVisible(true);
    }
}