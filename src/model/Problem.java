package model;

public interface Problem {
    String getName();
    int getTimeLimitMs();
}

class Insects implements Problem {
    public String getName() { return "Insects"; }
    public int getTimeLimitMs() { return 150000; }
}

class Weeds implements Problem {
    public String getName() { return "Weeds"; }
    public int getTimeLimitMs() { return 200000; }
}