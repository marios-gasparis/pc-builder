package gr.softeng.team16.domain;

public class Customer_Build extends Build{
      private boolean published;

    public Customer_Build(String name) {
        super(name);
        this.published=false;
    }

    public boolean isPublished() {
        return published;
    }

    public void setPublished(boolean published) {
        this.published = published;
    }
}
