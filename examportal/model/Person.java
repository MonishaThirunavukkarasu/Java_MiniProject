package model;

/**
 * Abstract class Person - Base class for Student and Teacher
 * OOP Concept: Abstraction, Encapsulation
 */
public abstract class Person {
    protected int id;
    protected String name;
    protected String email;

    public Person(int id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    public int getId()              { return id; }
    public void setId(int id)       { this.id = id; }
    public String getName()         { return name; }
    public void setName(String n)   { this.name = n; }
    public String getEmail()        { return email; }
    public void setEmail(String e)  { this.email = e; }

    // Abstract method - implemented by subclasses (Polymorphism)
    public abstract void display();
}
