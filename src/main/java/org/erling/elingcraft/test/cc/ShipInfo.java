package org.erling.elingcraft.test.cc;

public class ShipInfo {
    public ShipInfo setX(double X) {
        this.x = X;
        return this;
    }
    public ShipInfo setY(double Y){
        this.y = Y;
        return this;
    }
    public ShipInfo setZ(double Z){
        this.z = Z;
        return this;
    }
    public ShipInfo setID(Long id){
        this.id=id;
        return this;
    }

    public double x,y,z;
    public Long id;

}
