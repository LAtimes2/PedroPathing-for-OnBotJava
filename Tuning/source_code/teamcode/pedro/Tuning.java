package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.pedropathing.tuning.autotune.Procedure;
import com.pedropathing.tuning.autotune.Tuner;

import org.firstinspires.ftc.teamcode.pedro.procedures.ForesightTuner;
import org.firstinspires.ftc.teamcode.pedro.procedures.MecanumTuner;
import org.firstinspires.ftc.teamcode.pedro.procedures.PinpointTuner;
import org.firstinspires.ftc.teamcode.pedro.procedures.Tests;

public class Tuning {
    // Tuners go here
    @Tuner(name = "Mecanum Tuner")
    public static Procedure mecanumTuner() {
        return new MecanumTuner();
    }

    @Tuner(name = "Pinpoint Tuner")
    public static Procedure pinpointTuner() {
        return new PinpointTuner();
    }

//    @Tuner
//    public static Procedure octoquadTuner() {
//        return new OctoQuadTuner();
//    }

    @Tuner(name = "Foresight Tuner")
    public static Procedure foresightTuner() {
        Constants_Wrapper.logMessage("FOresigh Tuner");
        ///        Constants_Wrapper.initialize();
        return new ForesightTuner(Constants_Wrapper::getLocalizer, (hardwareMap) -> new Mecanum(hardwareMap, Constants_Wrapper.mecanumConfig));
 ///       return new ForesightTuner((hardwareMap) -> new PinpointLocalizer(hardwareMap, Constants_Wrapper.pinpointConfig), (hardwareMap) -> new Mecanum(hardwareMap, Constants_Wrapper.mecanumConfig));
///        return new ForesightTuner((hardwareMap) -> new OctoQuadLocalizer(hardwareMap, Constants.localizerConfig), (hardwareMap) -> new Mecanum(hardwareMap, Constants.drivetrainConfig));
    }

//    @Tuner
//    public static Procedure tests() {
//        return new Tests(hardwareMap -> new Mecanum(hardwareMap, Constants.drivetrainConfig), (hardwareMap -> new OctoQuadLocalizer(hardwareMap, Constants.localizerConfig)), null);
//    }

    @Tuner(name = "Tests")
    public static Procedure tests() {
///        Constants_Wrapper.initialize();
        return new Tests(hardwareMap -> new Mecanum(hardwareMap, Constants_Wrapper.mecanumConfig), (hardwareMap -> new PinpointLocalizer(hardwareMap, Constants_Wrapper.pinpointConfig)), () -> new Foresight(Constants_Wrapper.foresightConfig));
///        return new Tests(hardwareMap -> new Mecanum(hardwareMap, Constants_Wrapper.mecanumConfig), (hardwareMap -> Constants_Wrapper.getLocalizer(hardwareMap)), () -> new Foresight(Constants_Wrapper.foresightConfig));
    }
}
