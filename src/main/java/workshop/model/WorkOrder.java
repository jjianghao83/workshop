package workshop.model;

public class WorkOrder {
    private final String productModel;
    private final int targetQuantity;

    public WorkOrder(String productModel, int targetQuantity) {
        this.productModel = productModel;
        this.targetQuantity = targetQuantity;
    }

    public String getProductModel() {
        return productModel;
    }

    public int getTargetQuantity() {
        return targetQuantity;
    }

    @Override
    public String toString() {
        return "WorkOrder{productModel='" + productModel + "', targetQuantity=" + targetQuantity + "}";
    }
}
