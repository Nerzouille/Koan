#!/usr/bin/env python3
"""Per-phase frame times from `dumpsys gfxinfo <pkg> framestats`. Usage: phases.py <file> [budget ms]."""
import sys, statistics
# gfxinfo framestats: per frame phases in ms, for frames over the budget.
lines = open(sys.argv[1]).read().split('---PROFILEDATA---')
rows = []
for block in lines[1::2]:
    b = [l for l in block.strip().splitlines() if l]
    if not b: continue
    head = b[0].rstrip(',').split(',')
    for l in b[1:]:
        v = l.rstrip(',').split(',')
        if len(v) != len(head): continue
        d = dict(zip(head, map(int, v)))
        if d.get('Flags', 0) != 0: continue
        rows.append(d)
def ms(a, b, d): return (d[b] - d[a]) / 1e6
budget = float(sys.argv[2]) if len(sys.argv) > 2 else 16.6
keys = [('vsync late','IntendedVsync','Vsync'),('wait input','Vsync','HandleInputStart'),('input','HandleInputStart','AnimationStart'),('anim(compose)','AnimationStart','PerformTraversalsStart'),
        ('measure/layout','PerformTraversalsStart','DrawStart'),('record','DrawStart','SyncQueued'),
        ('sync','SyncStart','IssueDrawCommandsStart'),('issue(gpu cmd)','IssueDrawCommandsStart','SwapBuffers'),
        ('swap->done','SwapBuffers','FrameCompleted')]
slow = [d for d in rows if ms('IntendedVsync','FrameCompleted',d) > budget]
print(f'frames {len(rows)} slow {len(slow)}')
for name,a,b in keys:
    xs = [ms(a,b,d) for d in slow] or [0]
    allx = [ms(a,b,d) for d in rows] or [0]
    print(f'  {name:16} slow: p50 {statistics.median(xs):6.2f} max {max(xs):6.2f}   all p50 {statistics.median(allx):5.2f}')
