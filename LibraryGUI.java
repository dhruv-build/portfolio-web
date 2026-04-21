import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.io.*;
import java.util.*;
import java.text.SimpleDateFormat;

// ================= ISSUE RECORD =================
class IssueRecord implements Serializable {
    String studentName;
    String regNo;
    long issueDate;
    long dueDate;

    IssueRecord(String name, String reg, long issue, long due){
        studentName = name;
        regNo = reg;
        issueDate = issue;
        dueDate = due;
    }
}

// ================= BOOK CLASS =================
class Book implements Serializable {
    int id, quantity;
    String name, author;

    ArrayList<IssueRecord> issuedList = new ArrayList<>();

    Book(int id, String name, String author, int quantity) {
        this.id = id;
        this.name = name;
        this.author = author;
        this.quantity = quantity;
    }

    int getIssuedCount(){
        return issuedList.size();
    }

    int getAvailableCount(){
        return Math.max(0, quantity - issuedList.size());
    }

    String getStatus(){
        return (getAvailableCount() == 0) ? "Unavailable" : "Available";
    }
}

// ================= USER CLASS =================
class User implements Serializable {
    String username, password;
    User(String u, String p){ username = u; password = p; }
}

// ================= MAIN APP =================
public class LibraryGUI {

    static ArrayList<Book> list = new ArrayList<>();
    static ArrayList<User> users = new ArrayList<>();
    static DefaultTableModel model;

    static JLabel totalBooksLabel = new JLabel();
    static JLabel issuedLabel = new JLabel();
    static JLabel availableLabel = new JLabel();
    static JLabel fineLabel = new JLabel();

    static SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");

    public static void main(String[] args) {
        loadUsers();
        loginPage();
    }

    // ================= LOGIN =================
    static void loginPage(){
        JFrame f = new JFrame("Admin Login");
        f.setSize(300,200);
        f.setLayout(new GridLayout(3,2));

        JTextField user = new JTextField();
        JPasswordField pass = new JPasswordField();
        JButton login = new JButton("Login");
        JButton register = new JButton("Register");

        f.add(new JLabel("Username"));
        f.add(user);
        f.add(new JLabel("Password"));
        f.add(pass);
        f.add(login);
        f.add(register);

        login.addActionListener(e -> {
            for(User u : users){
                if(u.username.equals(user.getText()) &&
                   u.password.equals(new String(pass.getPassword()))){
                    f.dispose();
                    loadData();
                    mainGUI();
                    return;
                }
            }
            JOptionPane.showMessageDialog(f,"Invalid Login");
        });

        register.addActionListener(e -> {
            users.add(new User(user.getText(), new String(pass.getPassword())));
            saveUsers();
            JOptionPane.showMessageDialog(f,"Registered!");
        });

        f.setVisible(true);
    }

    // ================= MAIN UI =================
    static void mainGUI(){

        JFrame frame = new JFrame("Library System");
        frame.setSize(1200,700);
        frame.setLayout(new BorderLayout());

        JLabel dateTime = new JLabel();
        frame.add(dateTime, BorderLayout.NORTH);

        new javax.swing.Timer(1000, e -> {
            dateTime.setText("Date & Time: " + new Date().toString());
        }).start();

        // ================= DASHBOARD =================
        JPanel dashboard = new JPanel(new GridLayout(1, 4, 10, 10));
        dashboard.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        dashboard.add(totalBooksLabel);
        dashboard.add(issuedLabel);
        dashboard.add(availableLabel);
        dashboard.add(fineLabel);

        frame.add(dashboard, BorderLayout.SOUTH);

        // ================= TABLE =================
        String[] col = {"ID","Book","Author","Total","Issued","Available","Status"};
        model = new DefaultTableModel(col,0);
        JTable table = new JTable(model);

        frame.add(new JScrollPane(table), BorderLayout.CENTER);

        // ================= LEFT PANEL =================
        JPanel left = new JPanel(new GridLayout(18,1,5,5));

        JTextField id = new JTextField();
        JTextField name = new JTextField();
        JTextField author = new JTextField();
        JTextField qty = new JTextField();
        JTextField search = new JTextField();

        left.add(new JLabel("ID")); left.add(id);
        left.add(new JLabel("Book")); left.add(name);
        left.add(new JLabel("Author")); left.add(author);
        left.add(new JLabel("Qty")); left.add(qty);
        left.add(new JLabel("Search")); left.add(search);

        JButton add = new JButton("Add");
        JButton update = new JButton("Update");
        JButton delete = new JButton("Delete");
        JButton searchBtn = new JButton("Search Book");
        JButton issue = new JButton("Issue");
        JButton ret = new JButton("Return");
        JButton studentHistory = new JButton("Student History");
        JButton dateSearch = new JButton("Search by Date");
        JButton clear = new JButton("Clear");

        left.add(add);
        left.add(update);
        left.add(delete);
        left.add(searchBtn);
        left.add(issue);
        left.add(ret);
        left.add(studentHistory);
        left.add(dateSearch);
        left.add(clear);

        frame.add(left, BorderLayout.WEST);

        // ================= LOAD =================
        for(Book b : list) model.addRow(getRow(b));
        updateDashboard();

        // ================= ADD =================
        add.addActionListener(e -> {
            try{
                int newId = Integer.parseInt(id.getText());

                for(Book b:list){
                    if(b.id == newId){
                        JOptionPane.showMessageDialog(frame,"Duplicate ID");
                        return;
                    }
                }

                Book b = new Book(newId,name.getText(),author.getText(),
                        Integer.parseInt(qty.getText()));

                list.add(b);
                model.addRow(getRow(b));
                saveData();
                updateDashboard();

            }catch(Exception ex){
                JOptionPane.showMessageDialog(frame,"Invalid Input");
            }
        });

        // ================= UPDATE =================
        update.addActionListener(e -> {
            int row = table.getSelectedRow();
            if(row==-1) return;

            int idVal = (int)model.getValueAt(row,0);

            for(Book b:list){
                if(b.id == idVal){
                    b.name = name.getText();
                    b.author = author.getText();
                    b.quantity = Integer.parseInt(qty.getText());
                    updateRow(row,b);
                    saveData();
                    updateDashboard();
                    return;
                }
            }
        });

        // ================= DELETE =================
        delete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if(row==-1) return;

            int idVal = (int)model.getValueAt(row,0);
            list.removeIf(b -> b.id == idVal);
            model.removeRow(row);

            saveData();
            updateDashboard();
        });

        // ================= SEARCH BOOK =================
        searchBtn.addActionListener(e -> {
            String s = search.getText().toLowerCase();

            for(int i=0;i<list.size();i++){
                Book b = list.get(i);
                if(String.valueOf(b.id).equals(s) ||
                   b.name.toLowerCase().contains(s)){
                    table.setRowSelectionInterval(i,i);
                    return;
                }
            }
            JOptionPane.showMessageDialog(frame,"Not Found");
        });

        // ================= ISSUE (FIXED) =================
        issue.addActionListener(e -> {

            int row = table.getSelectedRow();
            if(row==-1) return;

            Book b = list.get(row);

            if(b.getAvailableCount() <= 0){
                JOptionPane.showMessageDialog(frame,"❌ Book Unavailable");
                return;
            }

            String student = JOptionPane.showInputDialog("Student Name:");
            String reg = JOptionPane.showInputDialog("Reg No:");
            String d = JOptionPane.showInputDialog("Days:");

            if(student==null || reg==null || d==null) return;

            int days = Integer.parseInt(d);

            long issueDate = System.currentTimeMillis();
            long dueDate = issueDate + days*24L*60*60*1000;

            b.issuedList.add(new IssueRecord(student,reg,issueDate,dueDate));

            updateRow(row,b);
            saveData();
            updateDashboard();
        });

        // ================= RETURN =================
        ret.addActionListener(e -> {

            int row = table.getSelectedRow();
            if(row==-1) return;

            Book b = list.get(row);

            String reg = JOptionPane.showInputDialog("Reg No:");
            if(reg==null) return;

            Iterator<IssueRecord> it = b.issuedList.iterator();

            while(it.hasNext()){
                IssueRecord r = it.next();

                if(r.regNo.equalsIgnoreCase(reg)){

                    long returnDate = System.currentTimeMillis();
                    long lateDays = (returnDate - r.dueDate)/(24L*60*60*1000);

                    int fine = 0;
                    if(lateDays > 15){
                        fine = (int)(lateDays-15)*5;
                    }

                    JOptionPane.showMessageDialog(frame,"Fine: ₹"+fine);

                    it.remove();
                    updateRow(row,b);
                    saveData();
                    updateDashboard();
                    return;
                }
            }

            JOptionPane.showMessageDialog(frame,"Not Found");
        });

        // ================= STUDENT HISTORY =================
        studentHistory.addActionListener(e -> {

            String reg = JOptionPane.showInputDialog("Enter Reg No:");
            if(reg==null) return;

            StringBuilder sb = new StringBuilder();
            int count = 0;

            for(Book b:list){
                for(IssueRecord r:b.issuedList){
                    if(r.regNo.equalsIgnoreCase(reg)){
                        count++;
                        sb.append("Book: ").append(b.name)
                          .append("\nStudent: ").append(r.studentName)
                          .append("\nIssue: ").append(sdf.format(new Date(r.issueDate)))
                          .append("\nDue: ").append(sdf.format(new Date(r.dueDate)))
                          .append("\n-----------------\n");
                    }
                }
            }

            if(count==0) JOptionPane.showMessageDialog(frame,"No Data");
            else JOptionPane.showMessageDialog(frame,new JScrollPane(new JTextArea(sb.toString())));
        });

        // ================= DATE SEARCH =================
        dateSearch.addActionListener(e -> {

            String input = JOptionPane.showInputDialog("Enter Date (dd-MM-yyyy):");
            if(input==null) return;

            StringBuilder sb = new StringBuilder();
            int count = 0;

            for(Book b:list){
                for(IssueRecord r:b.issuedList){

                    if(sdf.format(new Date(r.issueDate)).equals(input)){
                        count++;
                        sb.append("Book: ").append(b.name)
                          .append("\nStudent: ").append(r.studentName)
                          .append("\nReg: ").append(r.regNo)
                          .append("\n-----------------\n");
                    }
                }
            }

            if(count==0) JOptionPane.showMessageDialog(frame,"No Data");
            else JOptionPane.showMessageDialog(frame,new JScrollPane(new JTextArea(sb.toString())));
        });

        // ================= CLEAR =================
        clear.addActionListener(e -> {
            id.setText("");
            name.setText("");
            author.setText("");
            qty.setText("");
            search.setText("");
        });

        frame.setVisible(true);
    }

    // ================= ROW =================
    static Object[] getRow(Book b){
        return new Object[]{
                b.id,b.name,b.author,b.quantity,
                b.getIssuedCount(),
                b.getAvailableCount(),
                b.getStatus()
        };
    }

    static void updateRow(int row, Book b){
        for(int i=0;i<7;i++)
            model.setValueAt(getRow(b)[i],row,i);
    }

    // ================= DASHBOARD =================
    static void updateDashboard(){

        int total=0, issued=0;

        for(Book b:list){
            total += b.quantity;
            issued += b.issuedList.size();
        }

        totalBooksLabel.setText("Books: "+list.size());
        issuedLabel.setText("Issued: "+issued);
        availableLabel.setText("Available: "+Math.max(0,total-issued));
        fineLabel.setText("System Running");
    }

    // ================= FILE =================
    static void saveData(){ try{
        ObjectOutputStream o=new ObjectOutputStream(new FileOutputStream("books.dat"));
        o.writeObject(list); o.close();
    }catch(Exception e){} }

    static void loadData(){ try{
        ObjectInputStream i=new ObjectInputStream(new FileInputStream("books.dat"));
        list=(ArrayList<Book>)i.readObject(); i.close();
    }catch(Exception e){ list=new ArrayList<>(); } }

    static void saveUsers(){ try{
        ObjectOutputStream o=new ObjectOutputStream(new FileOutputStream("users.dat"));
        o.writeObject(users); o.close();
    }catch(Exception e){} }

    static void loadUsers(){ try{
        ObjectInputStream i=new ObjectInputStream(new FileInputStream("users.dat"));
        users=(ArrayList<User>)i.readObject(); i.close();
    }catch(Exception e){ users=new ArrayList<>(); } }
}