package org.example;

abstract class Person {

    private String name;
    private int age;

    protected Person(String name, int age) throws InvalidAgeException {
        if (age < 18){
            throw new InvalidAgeException("Invalid age");
        }
        this.name = name;
        this.age = age;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public abstract String getDetails();

}