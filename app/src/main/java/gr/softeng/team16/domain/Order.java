package gr.softeng.team16.domain;
import java.util.ArrayList;
import  java.util.List;



public class Order {

    private boolean accepted;

    private int OrderId;

    private int num_of_builds;

    private String status;

    private List<OrderLine> lines = new ArrayList<>();

    private CustomerAccount customerAccount;



    public Order(int OrderId,String status,boolean accepted,int num_of_builds,List<OrderLine> lines,
                 CustomerAccount customerAccount){

        this.OrderId = OrderId;
        this.status = status;
        this.accepted = accepted;
        this.num_of_builds = num_of_builds;
        this.lines = lines;
        this.customerAccount = customerAccount;

    }

    public boolean isAccepted() {
        return accepted;
    }

    public void setAccepted(boolean accepted) {
        this.accepted = accepted;
    }

    public int getOrderId() {
        return OrderId;
    }

    public void setOrderId(int orderId) {
        OrderId = orderId;
    }

    public int getNum_of_builds() {
        return num_of_builds;
    }

    public void setNum_of_builds(int num_of_builds) {
        this.num_of_builds = num_of_builds;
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

    public CustomerAccount getCustomerAccount() {
        return customerAccount;
    }

    public void setCustomerAccount(CustomerAccount customerAccount) {
        this.customerAccount = customerAccount;
    }
}
