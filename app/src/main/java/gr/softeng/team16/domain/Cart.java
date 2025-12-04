package gr.softeng.team16.domain;
import java.util.ArrayList;
import java.util.List;

public class Cart {


    private double totalPrice;

    private int numOfBuilds;

    private List<Quantity> quantityList = new ArrayList<>();

    public Cart(double totalPrice,int numOfBuilds,List<Quantity> quantityList){

        this.totalPrice = totalPrice;
        this.numOfBuilds = numOfBuilds;
        this.quantityList = quantityList;
    }

    public List<Quantity> getQuantityList() {
        return quantityList;
    }

    public void setQuantityList(List<Quantity> quantityList) {
        this.quantityList = quantityList;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public int getNumOfBuilds() {
        return numOfBuilds;
    }

    public void setNumOfBuilds(int numOfBuilds) {
        this.numOfBuilds = numOfBuilds;
    }


}
