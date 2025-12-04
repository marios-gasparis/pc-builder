package gr.softeng.team16.domain;
import java.util.ArrayList;
import  java.util.List;



public class Order {

    private static int nextOrderId = 67;
    private int OrderId;
    private int numOfProducts;
    private double totalPrice;
    private String status;
    private List<OrderLine> lines = new ArrayList<>();
    private CustomerAccount customerAccount;
    private Address address;
    private final PaymentService paymentService;


    public Order(List<OrderLine> lines,
                 CustomerAccount customerAccount, Address address){

        this.OrderId = nextOrderId++;
        this.status = "PENDING PAYMENT";
        this.lines = lines;
        this.customerAccount = customerAccount;
        this.address = address;

        this.totalPrice = 0.0;
        this.numOfProducts = 0;
        for (OrderLine line : lines) {
            this.numOfProducts += line.getQuantity();
            this.totalPrice += line.getProduct().getPrice() * line.getQuantity();
        }

        this.paymentService = new PaymentService(this);
    }

    public void processPayment(Card card) {
        boolean paymentSuccessful = this.paymentService.processPayment(card);
        if (paymentSuccessful) {
            this.status = "PENDING APPROVAL";
        } else {
            this.status = "PAYMENT FAILED";
        }
    }

    public int getOrderId() {
        return OrderId;
    }

    public void setOrderId(int orderId) {
        OrderId = orderId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<OrderLine> getLines() {
        return lines;
    }

    public void setLines(List<OrderLine> lines) {
        this.lines = lines;
    }

    public int getNumOfProducts() { return numOfProducts; }

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public CustomerAccount getCustomerAccount() {
        return customerAccount;
    }

    public void setCustomerAccount(CustomerAccount customerAccount) {
        this.customerAccount = customerAccount;
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }
}
