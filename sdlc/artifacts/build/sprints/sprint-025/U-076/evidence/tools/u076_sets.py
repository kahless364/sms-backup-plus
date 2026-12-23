#!/usr/bin/env python3
"""U-076: compare one targeted run's JUnit XML with the plan's derived outcome (plan 5.2 and 4.8).

usage: python -I -X utf8 u076_sets.py <results-dir> <RED|GREEN|M-1|...|M-9> [--no-succeeded]
Reads TEST-*.xml of WorkManagerSchedulerRegularBootTest (NEW), WorkManagerSchedulerTest (OLD) and, for RED,
U076LibraryProbeTest (PROBE). A case fails when its XML has <failure> or <error>. For each expected failure
the type must be an assertion (Truth or JUnit) and the first line of its message must contain the plan's
label. Every OLD case must pass. A probe p1a failure at an "H-2 (recorded" line is printed, not counted
(every STOP line of p1a comes before it). --no-succeeded: the two AC-3 (c) tests were removed (row D12): in RED they
are expected to fail at their precondition and probe p3 at its P-3 line; elsewhere they are absent.
Prints one line per failing or unexpected case and a RESULT line.
Exit 0 = matches; 1 = does not match; 2 = usage, or no XML for a class the run needs.
"""
import glob
import os
import sys
import xml.etree.ElementTree as ET

PKG = "com.zegoggles.smssync.service."
NEW, OLD, PROBE = PKG + "WorkManagerSchedulerRegularBootTest", PKG + "WorkManagerSchedulerTest", PKG + "U076LibraryProbeTest"
SUCC = ("regular_overOneTimeSeed_succeeded_registersPeriodic", "boot_overOneTimeSeed_succeeded_registersPeriodic")
ALL_NEW = [
    "boot_afterRegisteredRegular_keepsSamePeriodicEntry", "boot_afterRegularHasRun_keepsTheSchedule",
    "boot_nothingRegistered_registersPeriodic_wifiOnly", "boot_nothingRegistered_registersPeriodic_anyNetwork",
    "regular_overOneTimeSeed_enqueued_registersPeriodic", "regular_overOneTimeSeed_cancelled_registersPeriodic",
    "regular_overOneTimeSeed_succeeded_registersPeriodic", "boot_overOneTimeSeed_enqueued_registersPeriodic",
    "boot_overOneTimeSeed_cancelled_registersPeriodic", "boot_overOneTimeSeed_succeeded_registersPeriodic",
    "inv1_regularAndBoot_sequence1_oneNonTerminalPeriodic", "inv1_regularAndBoot_sequence2_oneNonTerminalPeriodic",
    "inv1_regularAndBoot_sequence3_oneNonTerminalPeriodic",
    "fallback_autoBackupOffBeforeFallback_enqueuesNothing", "fallback_degradedBeforeFallback_enqueuesNothing",
    "fallback_neverBeforeFallback_enqueuesNothing", "fallback_itselfFails_logsOnceAndDoesNotLoop",
    "never_minusOne_registersNothing", "never_zero_registersNothing", "never_afterRegistered_cancelsRegular",
    "boot_never_minusOne_registersNothing", "boot_never_zero_registersNothing", "boot_never_afterRegistered_cancelsRegular",
    "upgrade_neverSeed_boot_cancels", "upgrade_neverSeed_regular_cancels",
    "regular_belowMinimum_raisedTo900s", "regular_offeredValues_useOwnInterval", "never_incomingPathUnchanged",
    "boot_degraded_afterRegistered_leavesItUnchanged", "boot_degraded_never_cancelsNothing",
    "boot_leavesContentTriggerUnchanged", "boot_autoBackupOff_cancelsAll",
]
PERIODIC_BOOT = "after scheduleBootup(): the entry is periodic"
PERIODIC_CALL = "after the call: the entry is periodic"
JOB = "returned job"
SKIPPED = "the fallback ran and did not re-register (one line)"
ENQUEUES = "the enqueues (UPDATE, then the fallback, then none)"
NONTERM = "non-terminal entries under REGULAR"
SETS = {
    "RED": {
        "boot_afterRegisteredRegular_keepsSamePeriodicEntry": PERIODIC_BOOT,
        "boot_afterRegularHasRun_keepsTheSchedule": PERIODIC_BOOT,
        "boot_nothingRegistered_registersPeriodic_wifiOnly": PERIODIC_BOOT,
        "boot_nothingRegistered_registersPeriodic_anyNetwork": PERIODIC_BOOT,
        "regular_overOneTimeSeed_enqueued_registersPeriodic": PERIODIC_CALL,
        "regular_overOneTimeSeed_cancelled_registersPeriodic": PERIODIC_CALL,
        "regular_overOneTimeSeed_succeeded_registersPeriodic": PERIODIC_CALL,
        "boot_overOneTimeSeed_enqueued_registersPeriodic": PERIODIC_CALL,
        "boot_overOneTimeSeed_cancelled_registersPeriodic": PERIODIC_CALL,
        "boot_overOneTimeSeed_succeeded_registersPeriodic": PERIODIC_CALL,
        "inv1_regularAndBoot_sequence1_oneNonTerminalPeriodic": "that item is periodic",
        "inv1_regularAndBoot_sequence2_oneNonTerminalPeriodic": "that item is periodic",
        "inv1_regularAndBoot_sequence3_oneNonTerminalPeriodic": "non-terminal REGULAR-tagged items",
        "fallback_autoBackupOffBeforeFallback_enqueuesNothing": SKIPPED,
        "fallback_degradedBeforeFallback_enqueuesNothing": SKIPPED,
        "fallback_neverBeforeFallback_enqueuesNothing": SKIPPED,
        "fallback_itselfFails_logsOnceAndDoesNotLoop": ENQUEUES,
        "never_minusOne_registersNothing": JOB, "never_zero_registersNothing": JOB,
        "never_afterRegistered_cancelsRegular": JOB, "boot_never_minusOne_registersNothing": JOB,
        "boot_never_zero_registersNothing": JOB, "boot_never_afterRegistered_cancelsRegular": JOB,
        "upgrade_neverSeed_boot_cancels": JOB, "upgrade_neverSeed_regular_cancels": JOB,
    },
    "GREEN": {},
    "M-1": {
        "boot_afterRegisteredRegular_keepsSamePeriodicEntry": PERIODIC_BOOT,
        "boot_afterRegularHasRun_keepsTheSchedule": PERIODIC_BOOT,
        "boot_nothingRegistered_registersPeriodic_wifiOnly": PERIODIC_BOOT,
        "boot_nothingRegistered_registersPeriodic_anyNetwork": PERIODIC_BOOT,
        "boot_overOneTimeSeed_enqueued_registersPeriodic": PERIODIC_CALL,
        "boot_overOneTimeSeed_cancelled_registersPeriodic": PERIODIC_CALL,
        "boot_overOneTimeSeed_succeeded_registersPeriodic": PERIODIC_CALL,
        "inv1_regularAndBoot_sequence1_oneNonTerminalPeriodic": "that item is periodic",
        "boot_never_minusOne_registersNothing": JOB, "boot_never_zero_registersNothing": JOB,
        "boot_never_afterRegistered_cancelsRegular": JOB, "upgrade_neverSeed_boot_cancels": JOB,
    },
    "M-2": {
        "regular_overOneTimeSeed_enqueued_registersPeriodic": PERIODIC_CALL,
        "regular_overOneTimeSeed_cancelled_registersPeriodic": PERIODIC_CALL,
        "regular_overOneTimeSeed_succeeded_registersPeriodic": PERIODIC_CALL,
        "boot_overOneTimeSeed_enqueued_registersPeriodic": PERIODIC_CALL,
        "boot_overOneTimeSeed_cancelled_registersPeriodic": PERIODIC_CALL,
        "boot_overOneTimeSeed_succeeded_registersPeriodic": PERIODIC_CALL,
        "fallback_autoBackupOffBeforeFallback_enqueuesNothing": SKIPPED,
        "fallback_degradedBeforeFallback_enqueuesNothing": SKIPPED,
        "fallback_neverBeforeFallback_enqueuesNothing": SKIPPED,
        "fallback_itselfFails_logsOnceAndDoesNotLoop": ENQUEUES,
    },
    "M-3": {
        "boot_afterRegisteredRegular_keepsSamePeriodicEntry": "id (an in-place UPDATE keeps it)",
        "boot_afterRegularHasRun_keepsTheSchedule": "id (an in-place UPDATE keeps it)",
        "boot_overOneTimeSeed_enqueued_registersPeriodic": "fallback warnings",
        "boot_overOneTimeSeed_cancelled_registersPeriodic": "fallback warnings",
        "boot_overOneTimeSeed_succeeded_registersPeriodic": "fallback warnings",
    },
    "M-4": {
        "never_minusOne_registersNothing": JOB, "never_zero_registersNothing": JOB,
        "never_afterRegistered_cancelsRegular": JOB, "boot_never_minusOne_registersNothing": JOB,
        "boot_never_zero_registersNothing": JOB, "boot_never_afterRegistered_cancelsRegular": JOB,
        "upgrade_neverSeed_boot_cancels": JOB, "upgrade_neverSeed_regular_cancels": JOB,
    },
    "M-5": {"never_zero_registersNothing": JOB, "boot_never_zero_registersNothing": JOB},
    "M-6": {
        "never_afterRegistered_cancelsRegular": NONTERM, "boot_never_afterRegistered_cancelsRegular": NONTERM,
        "upgrade_neverSeed_boot_cancels": NONTERM, "upgrade_neverSeed_regular_cancels": NONTERM,
    },
    "M-7": {
        "fallback_autoBackupOffBeforeFallback_enqueuesNothing": "periodic entries under REGULAR",
        "fallback_degradedBeforeFallback_enqueuesNothing": "periodic entries under REGULAR",
        "fallback_neverBeforeFallback_enqueuesNothing": "periodic entries under REGULAR",
    },
    "M-8": {
        "boot_nothingRegistered_registersPeriodic_wifiOnly": "initialDelayMillis (the boot delay of a new registration)",
        "boot_nothingRegistered_registersPeriodic_anyNetwork": "initialDelayMillis (the boot delay of a new registration)",
    },
    "M-9": {"fallback_itselfFails_logsOnceAndDoesNotLoop": "failed-fallback warnings"},
}
PROBES = [
    "p1a_updateOverNeverRunPeriodic_keepsTheRegistration",
    "p1d_updateOverPeriodicThatHasRun_keepsTheNextRun",
    "p1b_updateOverOneTimeEnqueued_failsOnTheOperationOnly_thenCancelAndReenqueueReplacesIt",
    "p1b_updateOverOneTimeCancelled_failsOnTheOperationOnly_thenCancelAndReenqueueReplacesIt",
    "p3_oneTimeSeedReachesSucceeded_thenUpdateFailsAndCancelAndReenqueueReplacesIt",
    "p1c_updateOverCancelledPeriodicOrNothing_registersNew",
]
ASSERTION_TYPES = ("AssertionErrorWithFacts", "ComparisonFailureWithFacts", "AssertionError", "ComparisonFailure")


def read_cases(results):
    cases = {}
    for path in sorted(glob.glob(os.path.join(results, "TEST-*.xml"))):
        root = ET.parse(path).getroot()
        for tc in root.iter("testcase"):
            cls, name = tc.get("classname") or "", tc.get("name") or ""
            status, kind, first = "PASS", "", ""
            for tag, label in (("failure", "FAIL"), ("error", "ERROR"), ("skipped", "SKIP")):
                el = tc.find(tag)
                if el is not None:
                    status, kind = label, (el.get("type") or "")
                    message = el.get("message") or ""
                    first = message.split("\n", 1)[0]
                    break
            cases[(cls, name)] = (status, kind, first)
    return cases


def main(argv):
    args = [a for a in argv[1:] if a != "--no-succeeded"]
    no_succ = "--no-succeeded" in argv
    if len(args) != 2 or args[1] not in SETS:
        print(__doc__)
        return 2
    results, sid = args
    cases = read_cases(results)
    classes = {c for c, _ in cases}
    need = [NEW, OLD] + ([PROBE] if sid == "RED" else [])
    missing_class = [c for c in need if c not in classes]
    if missing_class:
        print("RESULT id=%s missing-class=%s verdict=does-not-match" % (sid, ",".join(c.rsplit(".", 1)[1] for c in missing_class)))
        return 2
    expected = dict(SETS[sid])
    names = list(ALL_NEW)
    if no_succ:
        if sid == "RED":
            for n in SUCC:
                expected[n] = "precondition: the seed's state"
        else:
            names = [n for n in names if n not in SUCC]
            for n in SUCC:
                expected.pop(n, None)
    bad = 0
    observed_fail = 0
    for n in names:
        status, kind, first = cases.get((NEW, n), ("ABSENT", "", ""))
        if status == "ABSENT":
            print("ABSENT %s" % n)
            bad += 1
            continue
        failed = status in ("FAIL", "ERROR")
        observed_fail += 1 if failed else 0
        if status == "SKIP":
            print("SKIP %s" % n)
            bad += 1
        elif n in expected:
            if not failed:
                print("MISSING-FAIL %s" % n)
                bad += 1
            else:
                type_ok = kind.replace("$", ".").rsplit(".", 1)[-1] in ASSERTION_TYPES
                label_ok = expected[n] in first
                ok = type_ok and label_ok
                print("%s %s type=%s label=%s" % ("FAIL-AS-EXPECTED" if ok else "FAIL-WRONG-REASON", n,
                                                   kind.rsplit(".", 1)[-1], "ok" if label_ok else "other"))
                bad += 0 if ok else 1
        elif failed:
            print("EXTRA-FAIL %s type=%s" % (n, kind.rsplit(".", 1)[-1]))
            bad += 1
    extra_new = sorted(name for (c, name) in cases if c == NEW and name not in names)
    for n in extra_new:
        print("UNKNOWN-CASE %s" % n)
        bad += 1
    old = [(name, v[0]) for (c, name), v in cases.items() if c == OLD]
    old_bad = [name for name, s in old if s != "PASS"]
    for n in old_bad:
        print("OLD-NOT-PASS %s" % n)
    bad += len(old_bad)
    probe_txt = "-"
    if sid == "RED":
        probe_bad = 0
        for p in PROBES:
            status, kind, first = cases.get((PROBE, p), ("ABSENT", "", ""))
            want_fail = no_succ and p.startswith("p3_")
            if want_fail:
                ok = status in ("FAIL", "ERROR") and "P-3" in first
            else:
                ok = status == "PASS"
            if not ok and p.startswith("p1a_") and status == "FAIL" and "H-2 (recorded" in first:
                print("PROBE-H2-RECORDED %s %s" % (p, first[:160]))
                continue
            if not ok:
                print("PROBE-%s %s %s" % ("NOT-AS-EXPECTED", p, first[:160]))
                probe_bad += 1
        bad += probe_bad
        probe_txt = "%d/%d" % (len(PROBES) - probe_bad, len(PROBES))
    print("RESULT id=%s new-cases=%d expected-fail=%d observed-fail=%d old=%d/%d probe=%s mismatches=%d verdict=%s" % (
        sid + (" --no-succeeded" if no_succ else ""), len(names), len(expected), observed_fail,
        len(old) - len(old_bad), len(old), probe_txt, bad, "matches" if bad == 0 else "does-not-match"))
    return 0 if bad == 0 else 1


if __name__ == "__main__":
    sys.exit(main(sys.argv))
