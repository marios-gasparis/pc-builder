package gr.softeng.team16.domain;

public class OrderLine {

    private int quantity;
    private Product product;


    public OrderLine() {
    }

    public OrderLine(Product product){
        this.quantity = 1;
        this.product = product;
    }
    
    public OrderLine(int quantity, Product product){
        this.quantity = quantity;
        this.product = product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }
}
