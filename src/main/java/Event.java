public abstract class Event implements Comparable<Event>{
    private final double time;

    public Event(double time) {
        this.time = time;
    }

    public double getTime() {
        return time;
    }

    @Override
    public int compareTo(Event other){
        return Double.compare(this.time, other.time);
    }
}
