package gr.softeng.team16.domain;

public class Admin_Build extends Build{
    private double discountPrice;

    public Admin_Build(String name) {
        super(name);
        this.discountPrice=this.getPrice()- (this.getPrice()*30/100);
    }

    public double getDiscountPrice() {
        return discountPrice;
    }

    public void setDiscountPrice(int discountPrice) {
        this.discountPrice = discountPrice;
    }
}
