package nl.onis.curiouscurses.mixin;

import net.minecraft.util.crash.CrashReport;
import nl.onis.curiouscurses.CuriousCursesMod;
import nl.onis.curiouscurses.utils.ErrorReporter;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CrashReport.class)
public abstract class CrashReportMixin {

    @Shadow
    @Final
    private Throwable cause;

    @Inject(method = "addDetails", at = @At("HEAD"))
    private void curiouscurses$nameTheMod(StringBuilder report, CallbackInfo ci) {
        try {
            if (ErrorReporter.involvesMod(cause)) {
                report.append("-- Curious Curses --\n")
                        .append("Details:\n")
                        .append("\tVersion: ").append(CuriousCursesMod.version()).append('\n')
                        .append("\tThis crash involves Curious Curses. Please report it, with this crash report, at:\n")
                        .append('\t').append(ErrorReporter.ISSUES_URL).append("\n\n");
            }
        } catch (Throwable ignored) {
            // Never let this get in the way of the crash report itself.
        }
    }
}