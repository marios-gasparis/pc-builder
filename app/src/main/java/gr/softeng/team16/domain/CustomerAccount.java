package gr.softeng.team16.domain;
import  java.util.ArrayList;
import  java.util.List;

public class CustomerAccount {


    private String name;

    private String username;

    private String email;

    private Cart cart;

    private Address address;

    private List<Card> cardList = new ArrayList<>();

    private List<Order> orders = new ArrayList<>();

    public CustomerAccount(String name, String username, String email, Cart cart,Address address,
                           List<Card> cardList,List<Order> orders){

        this.name = name;
        this.username = username;
        this.email = email;
        this.cart = cart;
        this.address = address;
        this.cardList = cardList;
        this.orders = orders;
    }

    public List<Order> getOrders() {
        return orders;
    }

    public void setOrders(List<Order> orders) {
        this.orders = orders;
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }

    public List<Card> getCardList() {
        return cardList;
    }

    public void setCardList(List<Card> cardList) {
        this.cardList = cardList;
    }

    public Cart getCart() {
        return cart;
    }

    public void setCart(Cart cart) {
        this.cart = cart;
    }


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
