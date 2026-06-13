package dev.falkia34.bricsx;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import picocli.CommandLine;

class AppTest {
  @Test
  void appHasCorrectCommandName() {
    var cmd = new CommandLine(new App());
    assertEquals("bricsx", cmd.getCommandName());
  }

  @Test
  void appShowsHelp() {
    var cmd = new CommandLine(new App());
    int exitCode = cmd.execute("--help");
    assertEquals(0, exitCode);
  }
}
