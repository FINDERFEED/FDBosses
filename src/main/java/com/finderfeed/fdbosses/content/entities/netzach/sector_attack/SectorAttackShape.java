package com.finderfeed.fdbosses.content.entities.netzach.sector_attack;

import com.finderfeed.fdbosses.BossUtil;
import com.finderfeed.fdlib.data_structures.Pair;
import com.finderfeed.fdlib.systems.shapes.FD2DShape;
import org.joml.Vector2f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

public class SectorAttackShape {

    private List<FD2DShape> shapes = new ArrayList<>();
    private List<FD2DShape> triangulatedShapes = new ArrayList<>();
    private Pair<Vector2f, Vector2f> bounds = new Pair<>(new Vector2f(), new Vector2f());

    public SectorAttackShape(){

    }

    public void setMaxXBound(float xBound){
        bounds.second.x = xBound;
    }

    public void setMaxZBound(float yBound){
        bounds.second.y = yBound;
    }

    public void setMinXBound(float xBound){
        bounds.first.x = xBound;
    }

    public void setMinZBound(float yBound){
        bounds.first.y = yBound;
    }

    public float getMinBoundX(){
        return bounds.first.x;
    }

    public float getMinBoundZ(){
        return bounds.first.y;
    }

    public float getMaxBoundX(){
        return bounds.second.x;
    }

    public float getMaxBoundZ(){
        return bounds.second.y;
    }

    private void trySetBoundsUsingShape(FD2DShape shape){
        for (var point : shape.getPoints()){

            var x = point.x;
            var z = point.z;

            if (x > this.getMaxBoundX()){
                this.setMaxXBound(x);
            }else if (x < this.getMinBoundX()){
                this.setMinXBound(x);
            }

            if (z > this.getMaxBoundZ()){
                this.setMaxZBound(z);
            }else if (z < this.getMinBoundZ()){
                this.setMinZBound(z);
            }

        }
    }

    public List<FD2DShape> getTriangulatedShapes() {
        return triangulatedShapes;
    }

    public SectorAttackShape addShape(FD2DShape shape){
        this.shapes.add(shape);
        this.triangulatedShapes.addAll(BossUtil.splitShapeToTriangles(shape));
        this.trySetBoundsUsingShape(shape);
        return this;
    }

    public List<FD2DShape> getShapes() {
        return shapes;
    }

}
