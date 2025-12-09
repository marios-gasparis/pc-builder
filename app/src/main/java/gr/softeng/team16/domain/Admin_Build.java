package gr.softeng.team16.domain;

public class Admin_Build extends Build{
    private double discountPrice;
    private boolean isOnDiscount;

    public Admin_Build(String name) {
        super(name);
        discountPrice=0.0;
        isOnDiscount=false;
    }
    public double getDiscountPrice() {
        return discountPrice;
    }

    public void setDiscountPrice(double discountPrice) {
        this.discountPrice = discountPrice;
    }

    public void getOnDiscount(){
        isOnDiscount=true;
    }
    public void isDiscounted(Admin_Build build){
        if (isOnDiscount){
            discountPrice= (build.getPrice() - build.getPrice()*30/100);
            setPrice(discountPrice);
        }
    }
}
