package bgu.spl.mics.application.objects;

import java.util.List;

/**
 * Represents a landmark in the environment map.
 * Landmarks are identified and updated by the FusionSlam service.
 */
public class LandMark {
    // TODO: Define fields and methods.
    private String Id;
    private String Description;
    private List<CloudPoint> Coordinates;

    public LandMark(String Id, String Description, List<CloudPoint> Coordinates){
        this.Id = Id;
        this.Description = Description;
        this.Coordinates = Coordinates;
    }
    public String getID(){return Id;}
    public String getDescription(){return Description;}
    public List<CloudPoint> getCoordinates(){return Coordinates;}
    public void setCoordinates(List<CloudPoint> coordinates){this.Coordinates=coordinates;}
}
