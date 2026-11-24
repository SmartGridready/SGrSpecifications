package validator;

public class DefaultMain {

    public static void main(String[] args) {
        if ((args != null) && (args.length > 0)) {
            final String argStr = (args != null) ? String.join(" ", args) : "";
            System.out.println("Args: " + argStr);
        } else {
            System.out.println("No args.");
        }
    }
}
