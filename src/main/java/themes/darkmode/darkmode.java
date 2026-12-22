package themes.darkmode;

import com.formdev.flatlaf.FlatDarkLaf;

public class darkmode
	extends FlatDarkLaf
{
	public static final String NAME = "darkmode";

	public static boolean setup() {
		return setup( new darkmode() );
	}

	public static void installLafInfo() {
		installLafInfo( NAME, darkmode.class );
	}

	@Override
	public String getName() {
		return NAME;
	}
}
