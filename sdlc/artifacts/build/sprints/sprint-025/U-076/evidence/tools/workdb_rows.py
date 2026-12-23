#!/usr/bin/env python3
"""U-076 AC-21: read WorkManager's database, copied off the emulator into a folder outside the repository.

usage: python -I -X utf8 workdb_rows.py <folder>
The folder holds androidx.work.workdb and, when the device had them, androidx.work.workdb-wal and -shm.
Prints one ENTRY line per WorkSpec under the unique names REGULAR, CONTENT_TRIGGER and INCOMING, one TAGGED
line per WorkSpec tagged REGULAR, then one SUMMARY line. Ids are cut to 8 characters; no other column of the
database is printed. Periodic means interval_duration > 0 (WorkManager 2.9.1 schema, read in its bytecode).
Exit 0 = read; 1 = no SQLite database in the folder, or a query failed.
"""
import os
import sqlite3
import sys

STATES = {0: "ENQUEUED", 1: "RUNNING", 2: "SUCCEEDED", 3: "FAILED", 4: "BLOCKED", 5: "CANCELLED"}
NON_TERMINAL = ("ENQUEUED", "RUNNING", "BLOCKED")


def main(argv):
    if len(argv) != 2:
        print(__doc__)
        return 1
    path = os.path.join(argv[1], "androidx.work.workdb")
    try:
        with open(path, "rb") as f:
            header = f.read(16)
    except OSError:
        header = b""
    if header != b"SQLite format 3\x00":
        print("db=unreadable")
        return 1
    try:
        con = sqlite3.connect(path)
        rows = con.execute(
            "SELECT n.name, s.id, s.state, s.worker_class_name, s.interval_duration, s.initial_delay, "
            "s.period_count, s.generation, s.last_enqueue_time, s.run_attempt_count FROM workname n JOIN workspec s ON s.id = n.work_spec_id "
            "WHERE n.name IN ('REGULAR', 'CONTENT_TRIGGER', 'INCOMING') ORDER BY n.name, s.id").fetchall()
        tagged = con.execute(
            "SELECT s.id, s.state, s.interval_duration, "
            "(SELECT group_concat(w.name) FROM workname w WHERE w.work_spec_id = s.id) "
            "FROM worktag t JOIN workspec s ON s.id = t.work_spec_id WHERE t.tag = 'REGULAR' ORDER BY s.id").fetchall()
        con.close()
    except sqlite3.Error as e:
        print("db=unreadable query-error=%s" % type(e).__name__)
        return 1
    counts = {"regular": 0, "periodic": 0, "onetime": 0, "nonterminal": 0, "nonterminal-periodic": 0,
              "trigger-nonterminal": 0, "incoming-nonterminal": 0}
    for name, sid, state, worker, interval, delay, periods, generation, enqueued, attempts in rows:
        st = STATES.get(state, str(state))
        periodic = interval > 0
        print("ENTRY name=%s id8=%s state=%s periodic=%s interval_ms=%d initial_delay_ms=%d period_count=%d "
              "generation=%d last_enqueue_ms=%d run_attempts=%d worker=%s" % (
                  name, sid[:8], st, "yes" if periodic else "no", interval, delay, periods, generation, enqueued,
                  attempts, worker.rsplit(".", 1)[-1]))
        if name == "REGULAR":
            counts["regular"] += 1
            counts["periodic" if periodic else "onetime"] += 1
            if st in NON_TERMINAL:
                counts["nonterminal"] += 1
                counts["nonterminal-periodic"] += 1 if periodic else 0
        elif name == "CONTENT_TRIGGER" and st in NON_TERMINAL:
            counts["trigger-nonterminal"] += 1
        elif name == "INCOMING" and st in NON_TERMINAL:
            counts["incoming-nonterminal"] += 1
    tagged_nt, elsewhere = 0, 0
    for sid, state, interval, names in tagged:
        st = STATES.get(state, str(state))
        names = names or ""
        print("TAGGED id8=%s state=%s periodic=%s names=%s" % (sid[:8], st, "yes" if interval > 0 else "no", names or "-"))
        if st in NON_TERMINAL:
            tagged_nt += 1
            if "REGULAR" not in names.split(","):
                elsewhere += 1
    print("SUMMARY regular-entries=%d regular-periodic=%d regular-onetime=%d regular-nonterminal=%d "
          "regular-nonterminal-periodic=%d tagged-regular-nonterminal=%d tagged-regular-elsewhere=%d "
          "content-trigger-nonterminal=%d incoming-nonterminal=%d" % (
              counts["regular"], counts["periodic"], counts["onetime"], counts["nonterminal"],
              counts["nonterminal-periodic"], tagged_nt, elsewhere, counts["trigger-nonterminal"],
              counts["incoming-nonterminal"]))
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
