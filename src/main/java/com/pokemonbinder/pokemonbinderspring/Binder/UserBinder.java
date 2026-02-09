package com.pokemonbinder.pokemonbinderspring.Binder;

import jakarta.persistence.*;

@Entity
@Table(name = "\"User_binders\"")
public class UserBinder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "\"user\"")
    private String user;

    @Column(name = "set")
    private String cardSet;

    @Column(name = "set_number")
    private String setNumber;

    @Column(name = "name")
    private String cardName;

    private int quantity;

    // FIXED: Map database column to camelCase field
    @Column(name = "binder_name")
    private String binderName;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getCardSet() {
        return cardSet;
    }

    public void setCardSet(String cardSet) {
        this.cardSet = cardSet;
    }

    public String getSetNumber() {
        return setNumber;
    }

    public void setSetNumber(String setNumber) {
        this.setNumber = setNumber;
    }

    public String getCardName() {
        return cardName;
    }

    public void setCardName(String cardName) {
        this.cardName = cardName;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    // CRITICAL: This getter makes JSON return "binderName" (camelCase)
    public String getBinderName() {
        return binderName;
    }

    public void setBinderName(String binderName) {
        this.binderName = binderName;
    }

    @Override
    public String toString() {
        return "UserBinder{" +
                "id=" + id +
                ", user='" + user + '\'' +
                ", cardSet='" + cardSet + '\'' +
                ", setNumber='" + setNumber + '\'' +
                ", cardName='" + cardName + '\'' +
                ", quantity=" + quantity +
                ", binderName='" + binderName + '\'' +
                '}';
    }
}