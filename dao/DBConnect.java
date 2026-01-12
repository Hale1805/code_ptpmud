/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package qlsv.dao;

import java.sql.Connection;
import java.sql.DriverManager;

/**
 *
 * @author MSI.PC
 */
public class DBConnect {
    //dao là viết tăt của Data Access Object (Đối tượng truy caapjj dữ liệu)
    
    public static Connection getConnection(){
        Connection cons = null;      //biến kết nối ban đầu là null, nếu kết nối thất bại thì nó sẽ return về biến này (null)
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");     //Nạp Driver(thư viện giúp giao tiếp với mysql)
            cons = DriverManager.getConnection("jdbc:mysql://localhost:3306/db_qlsv?useUnicode=true&characterEncoding=UTF-8", "root", "123456");   //Thực hiện kết nối
        } catch (Exception e) {
            e.printStackTrace();
        }
        return cons;   //nếu thành công thì trả về kết nối, fail thì trả về null
    }
    public static void main(String[] args) {
        System.out.println(getConnection());
    }
}
