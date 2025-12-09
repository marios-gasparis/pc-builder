package gr.softeng.team16.domain;

public class Customer_Build extends Build {
    private boolean published;


    public Customer_Build(String name) {
        super(name);
        published= false;
    }
    public void setPublished(boolean published) {
        this.published = published;
    }
    public boolean isPublished() {
        return published;
    }

    public  void publishBuild(){
        if (isCompleted()) {
            published = true;
        }
    }
}
