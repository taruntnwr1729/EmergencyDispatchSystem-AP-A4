public class GroundResponseUnit extends ResponseUnit {
    private double trafficFactor;

    public GroundResponseUnit(String id, String name, double maxSpeed, double trafficFactor) {
        super(id, name, maxSpeed);
        if (trafficFactor < 1.0) throw new InvalidOperationException("Traffic factor must be at least 1.0.");
        this.trafficFactor = trafficFactor;
    }

    @Override
    public double estimateArrivalTime(double distance) {
        return super.estimateArrivalTime(distance) * trafficFactor;
    }

    @Override
    public void move(double distance) {
        if (distance < 0) throw new InvalidOperationException("Distance cannot be negative.");
        System.out.printf("Ground unit %s travelling %.2f km with traffic factor %.2f.%n",
                getId(), distance, trafficFactor);
        super.move(distance);
    }

    public double getTrafficFactor() { return trafficFactor; }
}
