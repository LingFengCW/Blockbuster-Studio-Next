package lingfeng.bbsnext.camera.controller;

import lingfeng.bbsnext.camera.Camera;

public interface ICameraController
{
    public void setup(Camera camera, float transition);

    /**
     * Get camera controller priority. The camera controller with highest
     * priority will get picked.
     */
    public default int getPriority()
    {
        return 0;
    }

    public default void update()
    {}
}
