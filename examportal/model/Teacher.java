package model;

import java.io.Serializable;

/**
 * Teacher class - extends Person
 * OOP Concepts: Inheritance, Encapsulation, Polymorphism
 */
public class Teacher extends Person implements Serializable {
    private static final long serialVersionUID = 1L;

    private String subject;
    private String department;
    private String qualification;

    public Teacher(int id, String name, String email,
                   String subject, String department, String qualification) {
        super(id, name, email);
        this.subject = subject;
        this.department = department;
        this.qualification = qualification;
    }

    public String getSubject()                    { return subject; }
    public void setSubject(String subject)         { this.subject = subject; }
    public String getDepartment()                 { return department; }
    public void setDepartment(String department)  { this.department = department; }
    public String getQualification()              { return qualification; }
    public void setQualification(String q)        { this.qualification = q; }

    @Override
    public void display() {
        System.out.println("\nTeacher Details");
        System.out.println("ID            : " + id);
        System.out.println("Name          : " + name);
        System.out.println("Email         : " + email);
        System.out.println("Subject       : " + subject);
        System.out.println("Department    : " + department);
        System.out.println("Qualification : " + qualification);
    }
}
