package gr.softeng.team16.domain;

public class Quantity {

    private int quantity;
    private Product product;

    public Quantity(int quantity,Product product){

        this.quantity = quantity;
        this.product = product;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
