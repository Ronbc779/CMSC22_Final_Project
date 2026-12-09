public interface Problem{
    String getName();          // shown to the player
    int getTimeLimitMs();      // how long the player has to cure it (game milliseconds)
}

class Insects implements Problem{
    public String getName(){return "Insects";}
    public int getTimeLimitMs(){return 150000;}
}

class Weeds implements Problem{
    public String getName(){return "Weeds";}
    public int getTimeLimitMs(){return 200000;}
}