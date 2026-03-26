package renderer.core.camera;

import renderer.algebra.Matrix;
import renderer.algebra.SizeMismatchException;
import renderer.algebra.Vector;


/**
 * The Transformation class represents a transformation in 3D space.
 * author: cdehais
 */
public class Transformation {

    /**
     * The world to camera matrix.
     */
    private Matrix worldToCamera;
    /**
     * The 3x4 projection matrix.
     */
    private Matrix projection;
    /**
     * The 3x3 calibration matrix.
     */
    private Matrix calibration;

    /**
     * Creates a new Transformation object.
     */
    public Transformation() {
        final int w2cDim = 4;
        worldToCamera = Matrix.createIdentity("W2C", w2cDim);
        final int projRows = 3;
        final int projCols = 4;
        projection = new Matrix("P", projRows, projCols);
        final int calibDim = 3;
        calibration = Matrix.createIdentity("K", calibDim);
    }

    /**
     * Sets the lookAt transformation. repère monde -> repère caméra
     * @param eye a 3D vector representing the eye position
     * @param lookAtPoint a 3D vector representing the point to look at
     * @param up a 3D vector representing the up direction
     */
    public void setLookAt(final Vector eye, final Vector lookAtPoint, final Vector up) {
        try {
            // compute rotation
            // TODO
            
            //direction regard
            Vector z = lookAtPoint.subtract(eye);
            z = z.normalize(); //normalisé pour avoir seulement la direction (pas besoin de connaitre distance)
            //droite de la caméra
            Vector x = up.cross(z);
            x = x.normalize();
            //haut de la caméra
            Vector y = z.cross(x);
            y = y.normalize();

            Matrix N = new Matrix("N", 3, 3);
            N.setRow(0, x);
            N.setRow(1, y);
            N.setRow(2, z);

            // compute translation
            // TODO


            Vector T = new Vector("T",4);

            T = N.multiply(eye).scale(-1);

            //matrice rotaion et translation

            worldToCamera.setRow( 0, new Vector(x.get(0), x.get(1), x.get(2), T.get(0)) );
            worldToCamera.setRow( 1, new Vector(y.get(0), y.get(1), y.get(2), T.get(1)) );
            worldToCamera.setRow( 2, new Vector(z.get(0), z.get(1), z.get(2), T.get(2)) );


        } catch (Exception e) {
            e.printStackTrace();
        }

        System.out.println("Modelview matrix:\n" + worldToCamera);
    }

    /**
     * Sets the projection matrix.
     */
    public void setProjection() {
        // TODO

        projection.setRow (0, new Vector(1, 0, 0, 0));
        projection.setRow (1, new Vector(0, 1, 0, 0));
        projection.setRow (2, new Vector(0, 0, 1, 0));


        System.out.println("Projection matrix:\n" + projection);
    }

    /**
     * Sets the calibration matrix.
     * @param focal the focal length
     * @param width the width of the image
     * @param height the height of the image
     */
    public void setCalibration(double focal, double width, double height) {

        // TODO
        //ramener l'origine en bas à gauche
        calibration.setRow(0, new Vector(focal, 0, width/2));
        calibration.setRow(1, new Vector(0, focal, height/2));
        calibration.setRow(2, new Vector(0, 0, 1));




        System.out.println("Calibration matrix:\n" + calibration);
    }

    /**
     * Projects the given 3 dimensional point onto the screen.
     * The resulting Vector as its (x,y) coordinates in pixel, and its z coordinate
     * is the depth of the point in the camera coordinate system.
     * @param p a 3d vector representing a point
     * @return the projected point as a 3d vector, with (x,y) the pixel
     * coordinates and z the depth
     * @throws SizeMismatchException if the size of the input vector is not 3
     */
    public Vector projectPoint(Vector p) throws SizeMismatchException {
        // TODO
        Vector ps = new Vector(3);
        //il faut vecteur de taille 4 (1 = point et 0 = vecteur)
        Vector cam = worldToCamera.multiply(p.homogeneousPoint());
        //on sauvegarde profondeur pour la suite
        double z_saved = cam.getZ();
        //on projète puis on met à la bonne échelle
        ps = calibration.multiply(projection.multiply(cam));
        //on divise par z pour avoir la notion de profondeur (plus il est loin = z grand = quand on divise par z l'objet à l'air petit)
        ps = ps.scale(1/ps.getZ());
        //on remet le z qui à été écrasé par le z sauvegardé
        ps.set(2, z_saved);
        return ps;
    }

    /**
     * Transform a vector from world to camera coordinates.
     * @param v the vector to transform
     * @return the transformed vector
     * @throws SizeMismatchException if the size of the input vector is not 3
     */
    public Vector transformVector(final Vector v) {
        // Doing nothing special here because there is no scaling
        final Matrix m = worldToCamera.getSubMatrix(0, 0, 3, 3);
        return m.multiply(v);
    }

}
