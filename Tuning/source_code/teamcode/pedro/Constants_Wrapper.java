package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.drivetrain.Drivetrain;
import com.pedropathing.follower.Follower;
import com.pedropathing.localization.Localizer;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.OctoQuadConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ReadWriteFile;
import com.qualcomm.robotcore.util.RobotLog;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.internal.system.AppUtil;
import org.firstinspires.ftc.teamcode.pedro.procedures.PinpointTuner;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Timestamp;
import java.util.Date;
import java.util.OptionalDouble;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Constants_Wrapper {

    public enum LocalizerType
    {
        None,
        Pinpoint,
        OctoQuad
    }

    public enum AlgorithmType
    {
        None,
        Foresight
    }

    public static LocalizerType localizerType = LocalizerType.None;
    public static AlgorithmType algorithmType = AlgorithmType.None;
    public static MecanumConfig mecanumConfig = null;
    public static PinpointConfig pinpointConfig = null;
    public static OctoQuadConfig OctoQuadConfig = null;
    public static ForesightConfig foresightConfig = null;


    // dummy file to get path to settings directory
    static File settingsFile = AppUtil.getInstance().getSettingsFile("output.txt");
    static String outputFilename = (settingsFile.getParent() +
            "/../java/src/org/firstinspires/ftc/teamcode/pedro/pedroTuningResults.txt").replaceAll("/settings/..", "");
    static File outputFile = new File (outputFilename);
    static FileWriter outputFileWriter;

    static String constantsFilename = outputFile.getParent() + "/Constants.java";
    static File constantsFile = new File(constantsFilename);

    // an invalid value, returned from getDouble if parsed invalid number
    static final double INVALID = -999999.9;

    // initialize at instantiation
    static {
        initialize();
    }

    public static void initialize()
    {
        try {
            outputFileWriter = new FileWriter (outputFilename);
        } catch (IOException e) {
            RobotLog.ee("PedroConstants", "Can't open Log file " + outputFilename);
            throw new RuntimeException(e);
        }

        Date date= new java.util.Date();
        Timestamp timestamp = new Timestamp(date.getTime());
        logMessage("Created at " + timestamp);

        logMessage("Opening constants file " + constantsFilename);

        parseDrivetrain();

        parseLocalizer();

        parseAlgorithm();

        try {
            outputFileWriter.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

//    public static OctoQuadConfig localizerConfig = new OctoQuadConfig(c -> {
//        c.name.set("octoquad");
//        c.xPodPort.set(0);
//        c.yPodPort.set(1);
//        c.ticksPerUnit.set(505.316944406);
//        c.xPodOffset.set(2.6181102362204727);
//        c.yPodOffset.set(4.862204724409449);
//        c.xPodDirection.set(OctoQuad.EncoderDirection.REVERSE);
//        c.yPodDirection.set(OctoQuad.EncoderDirection.FORWARD);
//        c.globalDistanceUnit.set(DistanceUnit.INCH);
//        c.offsetUnits.set(DistanceUnit.INCH);
//        c.i2cRecoveryMode.set(OctoQuad.I2cRecoveryMode.MODE_1_PERIPH_RST_ON_FRAME_ERR);
//        c.headingScalar.set(0.9782953461916506);
//    });

//    public static ForesightConfig foresightConfig = new ForesightConfig(
//            c -> {
//                Controller primaryTranslationalForward = Controller.proportional(0.17093325545982527);
//                Controller secondaryTranslationalForward = Controller.proportional(0.06315527047170015);
//                Controller primaryTranslationalLateral = Controller.proportional(0.2511833431196349);
//                Controller secondaryTranslationalLateral = Controller.proportional(0.09280553354016499);
//
//                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
//                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));
//
//                c.coast.set(Controller.proportionalFeedforward(0.02056012966589839));
//                c.brake.set(Controller.proportionalFeedforward(0.01747611021601363));
//
//                c.headingFeedback.set(Controller.proportional(6.3456625130883815));
//                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.06411745227122594, 0.002723216407069673));
//
//                c.linearBrakeCoefficients.set(Matrix.diag(0.042949429668350414, 0.042955872445727274));
//                c.quadraticBrakeCoefficients.set(Matrix.diag(0.0019615448323202014, 0.0022127861985189925));
//
//                c.maxAchievableForwardVelocity.set(49.24315034293753);
//                c.maxAchievableStrafeVelocity.set(44.75438389286493);
//                c.naturalForwardDeceleration.set(43.60689562732942);
//                c.naturalStrafeDeceleration.set(65.22385129704244);
//            }
//    );

    public static Follower create(HardwareMap hardwareMap) {

        return new Follower(
                getLocalizer(hardwareMap),
                new Mecanum(hardwareMap, mecanumConfig),
                new Foresight(foresightConfig)
        );
    }

    private static double getDouble(String line)
    {
        // returns a number between last set of parentheses in the line
        String constantRegex = ".*\\((.*?)\\)";
        Pattern doublePattern = Pattern.compile(constantRegex);

        double returnValue = 0.0;

        Matcher matcher = doublePattern.matcher(line);
        if (matcher.find()) {
            try {
                returnValue = Double.parseDouble(matcher.group(1));
            } catch (NumberFormatException e) {
                returnValue = INVALID;
            }
        }

        return returnValue;
    }

    private static double getFirstDouble(String line)
    {
        // returns a number between parenthesis and comma - (first, second)
        String constantRegex = ".*\\((.*?),";
        Pattern doublePattern = Pattern.compile(constantRegex);

        double returnValue = 0.0;

        Matcher matcher = doublePattern.matcher(line);
        if (matcher.find()) {
            try {
                returnValue = Double.parseDouble(matcher.group(1));
            } catch (NumberFormatException e) {
                returnValue = INVALID;
            }
        }

        return returnValue;
    }

    private static double getSecondDouble(String line)
    {
        // returns a number between comma and parenthesis - (first, second)
        String constantRegex = ".*\\(.*?,\\s+(.*?)[,\\)]";
        Pattern doublePattern = Pattern.compile(constantRegex);

        double returnValue = 0.0;

        Matcher matcher = doublePattern.matcher(line);
        if (matcher.find()) {
            try {
                returnValue = Double.parseDouble(matcher.group(1));
            } catch (NumberFormatException e) {
                returnValue = INVALID;
            }
        }

        return returnValue;
    }

    private static String getString(String line)
    {
        String constantRegex = ".*?\"(.*)\"";
        Pattern stringPattern = Pattern.compile(constantRegex);

        String returnValue = "";

        Matcher matcher = stringPattern.matcher(line);
        if (matcher.find()) {
            returnValue = matcher.group(1);
        }

        return returnValue;
    }

    public static Localizer getLocalizer (HardwareMap hardwareMap)
    {
        Localizer localizer = null;

        if (localizerType == LocalizerType.Pinpoint) {
            localizer = new PinpointLocalizer(hardwareMap, pinpointConfig);
        }

        return localizer;
    }

    private static void logMessage(String message) {
        RobotLog.ii("PedroConstants", message);
        try {
            outputFileWriter.write(message + "\n");
        } catch (IOException e) {
            RobotLog.ee("PedroConstants", "IOException in logMessage");
            throw new RuntimeException(e);
        }
    }


    private static void logErrorMessage(String message) {
        RobotLog.ee("PedroConstants", message);
        try {
            outputFileWriter.write("*** ERROR:" + message + "\n");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    // skips comments. returns null if at end of file
    private static String getNextLine(Scanner scanner) {
        boolean done = false;
        boolean inBlockComment = false;
        String line = null;

        while (!done) {
            // if at end of file
            if (!scanner.hasNextLine()) {
                done = true;
            }

            if (!done) {
                line = scanner.nextLine().trim();

                // Check if we are already inside a block comment
                if (inBlockComment) {
                    if (line.contains("*/")) {
                        inBlockComment = false;
                        // If there is code after '*/' on the same line, you can slice or handle it here
                        String remainder = line.substring(line.indexOf("*/") + 2).trim();
                        if (!remainder.startsWith("//")) {
                            done = true;
                            line = remainder;
                        }
                    }
                }
            }

            if (!done) {
                // Check for start of a block comment /* ... */
                if (line.contains("/*")) {
                    // Check if it also closes on the same line like /* single-line block comment */
                    int startIndex = line.indexOf("/*");
                    int endIndex = line.indexOf("*/", startIndex);

                    if (endIndex != -1) {
                        // It opens and closes on the same line: strip it out
                        line = line.substring(0, startIndex) + line.substring(endIndex + 2);
                        line = line.trim();
                        done = true;
                    } else {
                        // Block comment starts here and continues to future lines
                        inBlockComment = true;

                        // NOTE: this line is thrown away due to difficulty of maintaining
                        // state between calls. So it assumes comment starts at beginning
                        // of the line (probably a good asumption)
                        line = line.substring(0, startIndex).trim();
                    }
                }
            }

            if (!done && !inBlockComment) {
                // Skip single-line comments (e.g., //)
                if (line.startsWith("//")) {
                    // skip line and continue
                } else {
                    done = true;
                }
            }
        }

        return line;
    }

    private static void parseDrivetrain() {
        int itemsFound = 0;
        String frontLeftName = "";
        String frontRightName = "";
        String backLeftName = "";
        String backRightName = "";
        DcMotorSimple.Direction frontLeftDirection = DcMotorSimple.Direction.FORWARD;
        DcMotorSimple.Direction frontRightDirection = DcMotorSimple.Direction.FORWARD;
        DcMotorSimple.Direction backLeftDirection = DcMotorSimple.Direction.FORWARD;
        DcMotorSimple.Direction backRightDirection = DcMotorSimple.Direction.FORWARD;

        try (Scanner scanner = new Scanner(constantsFile)) {
            logMessage("--- Drivetrain: Found Constants file ---");

            while (scanner.hasNextLine()) {
                String line = getNextLine(scanner);

                if (line != null) {

                    if (line.contains(" MecanumConfig "))
                    {
                        logMessage("* Using Mecanum drivetrain");
                    }

                    if (line.contains("c.frontLeftName.set")) {
                        frontLeftName = getString(line);
                        itemsFound++;
                        logMessage("frontLeftName: " + frontLeftName);
                    }

                    if (line.contains("c.frontRightName.set")) {
                        frontRightName = getString(line);
                        itemsFound++;
                        logMessage("frontRightName: " + frontRightName);
                    }

                    if (line.contains("c.backLeftName.set")) {
                        backLeftName = getString(line);
                        itemsFound++;
                        logMessage("backLeftName: " + backLeftName);
                    }

                    if (line.contains("c.backRightName.set")) {
                        backRightName = getString(line);
                        itemsFound++;
                        logMessage("backRightName: " + backRightName);
                    }

                    if (line.contains("c.frontLeftDirection.set"))
                    {
                        if (line.contains("REVERSE")) {
                            frontLeftDirection = DcMotorSimple.Direction.REVERSE;
                        }
                        itemsFound++;
                        logMessage("frontLeftDirection: " + frontLeftDirection.toString());
                    }

                    if (line.contains("c.frontRightDirection.set") )
                    {
                        if (line.contains("REVERSE")) {
                            frontRightDirection = DcMotorSimple.Direction.REVERSE;
                        }
                        itemsFound++;
                        logMessage("frontRightDirection: " + frontRightDirection.toString());
                    }

                    if (line.contains("c.backLeftDirection.set"))
                    {
                        if (line.contains("REVERSE")) {
                            backLeftDirection = DcMotorSimple.Direction.REVERSE;
                        }
                        itemsFound++;
                        logMessage("backLeftDirection: " + backLeftDirection.toString());
                    }

                    if (line.contains("c.backRightDirection.set"))
                    {
                        if (line.contains("REVERSE")) {
                            backRightDirection = DcMotorSimple.Direction.REVERSE;
                        }
                        itemsFound++;
                        logMessage("backRightDirection: " + backRightDirection.toString());
                    }
                }
            }
        } catch (FileNotFoundException e) {
            logErrorMessage("The specified Java file was not found. " + e.getMessage());
        }

        // need to be final for lambda expression below
        String finalFrontLeftName = frontLeftName;
        String finalFrontRightName = frontRightName;
        String finalBackLeftName = backLeftName;
        String finalBackRightName = backRightName;
        DcMotorSimple.Direction finalFrontLeftDirection = frontLeftDirection;
        DcMotorSimple.Direction finalFrontRightDirection = frontRightDirection;
        DcMotorSimple.Direction finalBackLeftDirection = backLeftDirection;
        DcMotorSimple.Direction finalBackRightDirection = backRightDirection;

        if (itemsFound == 8) {
            mecanumConfig = new MecanumConfig(c -> {
                c.frontLeftName.set(finalFrontLeftName);
                c.frontRightName.set(finalFrontRightName);
                c.backLeftName.set(finalBackLeftName);
                c.backRightName.set(finalBackRightName);
                c.frontLeftDirection.set(finalFrontLeftDirection);
                c.frontRightDirection.set(finalFrontRightDirection);
                c.backLeftDirection.set(finalBackLeftDirection);
                c.backRightDirection.set(finalBackRightDirection);
            });
            logMessage("* Mecanum Drivetrain configuration successfully initialized");
        }
        else
        {
            // parsing didn't find all the necessary data
            mecanumConfig = null;
            logErrorMessage("Mecanum Drivetrain: not enough items found in definition");
        }
    }

    private static void parseLocalizer() {

        int itemsFound = 0;
        String name = "";
        boolean customPodScalar = false;
        GoBildaPinpointDriver.GoBildaOdometryPods podType = GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD;
        double ticksPerUnit = 0.0;
        double xPodOffset = 0.0;
        double yPodOffset = 0.0;
        GoBildaPinpointDriver.EncoderDirection xPodDirection = GoBildaPinpointDriver.EncoderDirection.FORWARD;
        GoBildaPinpointDriver.EncoderDirection yPodDirection = GoBildaPinpointDriver.EncoderDirection.FORWARD;

        try (Scanner scanner = new Scanner(constantsFile)) {
            logMessage("--- Localizer: Found Constants file ---");

            while (scanner.hasNextLine()) {
                String line = getNextLine(scanner);

                if (line != null) {
////                    logMessage("line: " + line);

                    if (line.contains(" PinpointConfig "))
                    {
                        localizerType = LocalizerType.Pinpoint;
                        logMessage("* Using Pinpoint localizer");
                    }

                    if (line.contains("c.name.set")) {
                        name = getString(line);
                        itemsFound++;
                        logMessage("name: " + name);
                    }

                    if (line.contains("c.podType.set")) {
                        if (line.contains("goBILDA_SWINGARM_POD")) {
                            podType = GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_SWINGARM_POD;
                        }
                        itemsFound++;
                        customPodScalar = false;
                        logMessage("podType: " + podType.toString());
                    }

                    if (line.contains("c.ticksPerUnit.set")) {
                        ticksPerUnit = getDouble(line);
                        itemsFound++;
                        customPodScalar = true;
                        logMessage("ticksPerUnit: " + ticksPerUnit);
                    }

                    if (line.contains("c.xPodOffset.set")) {
                        xPodOffset = getDouble(line);
                        itemsFound++;
                        logMessage("xPodOffset: " + xPodOffset);
                    }

                    if (line.contains("c.yPodOffset.set")) {
                        yPodOffset = getDouble(line);
                        itemsFound++;
                        logMessage("yPodOffset: " + yPodOffset);
                    }

                    if (line.contains("c.xPodDirection.set")) {
                        if (line.contains("REVERSED")) {
                            xPodDirection = GoBildaPinpointDriver.EncoderDirection.REVERSED;
                        }
                        itemsFound++;
                        logMessage("xPodDirection: " + xPodDirection.toString());
                    }

                    if (line.contains("c.yPodDirection.set")) {
                        if (line.contains("REVERSED")) {
                            yPodDirection = GoBildaPinpointDriver.EncoderDirection.REVERSED;
                        }
                        itemsFound++;
                        logMessage("yPodDirection: " + yPodDirection.toString());
                    }
                }
            }
        } catch (FileNotFoundException e) {
            logErrorMessage("The specified Java file was not found. " + e.getMessage());
        }

        // need to be final for lambda expression below
        String finalName = name;
        boolean finalCustomPodScalar = customPodScalar;
        GoBildaPinpointDriver.GoBildaOdometryPods finalPodType = podType;
        OptionalDouble finalTicksPerUnit = OptionalDouble.of(ticksPerUnit);
        double finalXPodOffset = xPodOffset;
        double finalYPodOffset = yPodOffset;
        GoBildaPinpointDriver.EncoderDirection finalXPodDirection = xPodDirection;
        GoBildaPinpointDriver.EncoderDirection finalYPodDirection = yPodDirection;

        if (localizerType == LocalizerType.Pinpoint) {
            if (itemsFound == 6) {
                pinpointConfig = new PinpointConfig(c -> {
                    c.name.set(finalName);
                    if (finalCustomPodScalar)
                    {
                        c.ticksPerUnit.set(finalTicksPerUnit);
                    }
                    else
                    {
                        c.podType.set(finalPodType);
                    }
                    c.xPodOffset.set(finalXPodOffset);
                    c.yPodOffset.set(finalYPodOffset);
                    c.xPodDirection.set(finalXPodDirection);
                    c.yPodDirection.set(finalYPodDirection);
                    c.globalDistanceUnit.set(DistanceUnit.INCH);
                    c.offsetUnits.set(DistanceUnit.INCH);
                });

                logMessage("* Pinpoint Localizer configuration successfully initialized");
            } else {
                // parsing didn't find all the necessary data
                pinpointConfig = null;
                logErrorMessage("Pinpoint Localizer: not enough items found in definition");
            }
        }
        else {
            logErrorMessage("Localizer Config definition not found in Constants file");
        }
    }

    private static void parseAlgorithm() {

        int itemsFound = 0;
        double primaryTranslationalForwardValue = 0.0;
        double secondaryTranslationalForwardValue = 0.0;
        double primaryTranslationalLateralValue = 0.0;
        double secondaryTranslationalLateralValue = 0.0;
        double forwardTranslationalThreshold = 0.0;
        double lateralTranslationalThreshold = 0.0;
        double coastValue = 0.0;
        double brakeValue = 0.0;
        double headingFeedback = 0.0;
        double headingBrakeCoefficient1 = 0.0;
        double headingBrakeCoefficient2 = 0.0;
        double linearBrakeCoefficient1 = 0.0;
        double linearBrakeCoefficient2 = 0.0;
        double quadraticBrakeCoefficient1 = 0.0;
        double quadraticBrakeCoefficient2 = 0.0;
        double maxAchievableForwardVelocity = 0.0;
        double maxAchievableStrafeVelocity = 0.0;
        double naturalForwardDeceleration = 0.0;
        double naturalStrafeDeceleration = 0.0;

        try (Scanner scanner = new Scanner(constantsFile)) {
            logMessage("--- Algorithm: Found Constants file ---");

            while (scanner.hasNextLine()) {
                String line = getNextLine(scanner);

                if (line != null) {
////                    logMessage("line: " + line);

                    if (line.contains(" ForesightConfig "))
                    {
                        algorithmType = AlgorithmType.Foresight;
                        logMessage("* Using Foresight algorithm");
                    }

                    if (line.contains("Controller primaryTranslationalForward")) {
                        primaryTranslationalForwardValue = getDouble(line);
                        itemsFound++;
                        logMessage("primaryTranslationalForward: " + primaryTranslationalForwardValue);
                    }

                    if (line.contains("Controller secondaryTranslationalForward")) {
                        secondaryTranslationalForwardValue = getDouble(line);
                        itemsFound++;
                        logMessage("secondaryTranslationalForward: " + secondaryTranslationalForwardValue);
                    }

                    if (line.contains("Controller primaryTranslationalLateral")) {
                        primaryTranslationalLateralValue = getDouble(line);
                        itemsFound++;
                        logMessage("primaryTranslationalLateral: " + primaryTranslationalLateralValue);
                    }

                    if (line.contains("Controller secondaryTranslationalLateral")) {
                        secondaryTranslationalLateralValue = getDouble(line);
                        itemsFound++;
                        logMessage("secondaryTranslationalLateral: " + secondaryTranslationalLateralValue);
                    }

                    if (line.contains("c.forwardTranslational.set")) {
                        forwardTranslationalThreshold = getFirstDouble(line);
                        itemsFound++;
                        logMessage("forwardTranslationalThreshold: " + forwardTranslationalThreshold);
                    }

                    if (line.contains("c.strafeTranslational.set")) {
                        lateralTranslationalThreshold = getFirstDouble(line);
                        itemsFound++;
                        logMessage("lateralTranslationalThreshold: " + lateralTranslationalThreshold);
                    }

                    if (line.contains("c.coast.set")) {
                        coastValue = getDouble(line);
                        itemsFound++;
                        logMessage("coast: " + coastValue);
                    }

                    if (line.contains("c.brake.set")) {
                        brakeValue = getDouble(line);
                        itemsFound++;
                        logMessage("brake: " + brakeValue);
                    }

                    if (line.contains("c.headingFeedback.set")) {
                        headingFeedback = getDouble(line);
                        itemsFound++;
                        logMessage("headingFeedback: " + headingFeedback);
                    }

                    if (line.contains("c.headingBrakeCoefficients.set")) {
                        headingBrakeCoefficient1 = getFirstDouble(line);
                        headingBrakeCoefficient2 = getSecondDouble(line);
                        itemsFound++;
                        logMessage("headingBrakeCoefficients: " + headingBrakeCoefficient1 + ", " + headingBrakeCoefficient2);
                    }

                    if (line.contains("c.linearBrakeCoefficients.set")) {
                        linearBrakeCoefficient1 = getFirstDouble(line);
                        linearBrakeCoefficient2 = getSecondDouble(line);
                        itemsFound++;
                        logMessage("linearBrakeCoefficients: " + linearBrakeCoefficient1 + ", " + linearBrakeCoefficient2);
                    }

                    if (line.contains("c.quadraticBrakeCoefficients.set")) {
                        quadraticBrakeCoefficient1 = getFirstDouble(line);
                        quadraticBrakeCoefficient2 = getSecondDouble(line);
                        itemsFound++;
                        logMessage("quadraticBrakeCoefficients: " + quadraticBrakeCoefficient1 + ", " + quadraticBrakeCoefficient2);
                    }

                    if (line.contains("c.maxAchievableForwardVelocity.set")) {
                        maxAchievableForwardVelocity = getDouble(line);
                        itemsFound++;
                        logMessage("maxAchievableForwardVelocity: " + maxAchievableForwardVelocity);
                    }

                    if (line.contains("c.maxAchievableStrafeVelocity.set")) {
                        maxAchievableStrafeVelocity = getDouble(line);
                        itemsFound++;
                        logMessage("maxAchievableStrafeVelocity: " + maxAchievableStrafeVelocity);
                    }

                    if (line.contains("c.naturalForwardDeceleration.set")) {
                        naturalForwardDeceleration = getDouble(line);
                        itemsFound++;
                        logMessage("naturalForwardDeceleration: " + naturalForwardDeceleration);
                    }

                    if (line.contains("c.naturalStrafeDeceleration.set")) {
                        naturalStrafeDeceleration = getDouble(line);
                        itemsFound++;
                        logMessage("naturalStrafeDeceleration: " + naturalStrafeDeceleration);
                    }

                }
            }
        } catch (FileNotFoundException e) {
            logErrorMessage("The specified Java file was not found. " + e.getMessage());
        }

        // need to be final for lambda expression below
        Controller primaryTranslationalForward = Controller.proportional(primaryTranslationalForwardValue);
        Controller secondaryTranslationalForward = Controller.proportional(secondaryTranslationalForwardValue);
        double finalForwardTranslationalThreshold = forwardTranslationalThreshold;
        Controller primaryTranslationalLateral = Controller.proportional(primaryTranslationalLateralValue);
        Controller secondaryTranslationalLateral = Controller.proportional(secondaryTranslationalLateralValue);
        double finalLateralTranslationalThreshold = lateralTranslationalThreshold;
        double finalCoastValue = coastValue;
        double finalBrakeValue = brakeValue;
        double finalHeadingFeedback = headingFeedback;
        double finalHeadingBrakeCoefficient1 = headingBrakeCoefficient1;
        double finalHeadingBrakeCoefficient2 = headingBrakeCoefficient2;
        double finalLinearBrakeCoefficient1 = linearBrakeCoefficient1;
        double finalLinearBrakeCoefficient2 = linearBrakeCoefficient2;
        double finalQuadraticBrakeCoefficient1 = quadraticBrakeCoefficient1;
        double finalQuadraticBrakeCoefficient2 = quadraticBrakeCoefficient2;
        double finalMaxAchievableForwardVelocity = maxAchievableForwardVelocity;
        double finalMaxAchievableStrafeVelocity = maxAchievableStrafeVelocity;
        double finalNaturalForwardDeceleration = naturalForwardDeceleration;
        double finalNaturalStrafeDeceleration = naturalStrafeDeceleration;

        if (algorithmType == AlgorithmType.Foresight) {
            if (itemsFound == 16) {
                foresightConfig = new ForesightConfig(c -> {
                    c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(finalForwardTranslationalThreshold, primaryTranslationalForward));
                    c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(finalLateralTranslationalThreshold, primaryTranslationalLateral));

                    c.coast.set(Controller.proportionalFeedforward(finalCoastValue));
                    c.brake.set(Controller.proportionalFeedforward(finalBrakeValue));

                    c.headingFeedback.set(Controller.proportional(finalHeadingFeedback));
                    c.headingBrakeCoefficients.set(Vector2D.cartesian(finalHeadingBrakeCoefficient1, finalHeadingBrakeCoefficient2));

                    c.linearBrakeCoefficients.set(Matrix.diag(finalLinearBrakeCoefficient1, finalLinearBrakeCoefficient2));
                    c.quadraticBrakeCoefficients.set(Matrix.diag(finalQuadraticBrakeCoefficient1, finalQuadraticBrakeCoefficient2));

                    c.maxAchievableForwardVelocity.set(finalMaxAchievableForwardVelocity);
                    c.maxAchievableStrafeVelocity.set(finalMaxAchievableStrafeVelocity);
                    c.naturalForwardDeceleration.set(finalNaturalForwardDeceleration);
                    c.naturalStrafeDeceleration.set(finalNaturalStrafeDeceleration);
                });
                logMessage("* Foresight Algorithm configuration successfully initialized");
            } else {
                // parsing didn't find all the necessary data
                foresightConfig = null;
                logErrorMessage("Foresight Algorithm: not enough items found in definition");
            }
        }
        else {
            logErrorMessage("Algorithm Config definition not found in Constants file");
        }
    }

}