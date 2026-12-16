#!/usr/bin/env python3
"""Generates docs/assets/predicate-*.svg: the classes behind a predicate and a predicate before and after simplify."""

import build as b

EDGE = 40  # plate edge 16 and its margin 24
ROW_H, ROW_GAP = 32, 8  # a class in its branch, the gap between two

BRANCHES = [
	("unary.standard", "StandardPredicate", "answers by itself", [
		("Always", "always()"), ("Never", "never()"), ("IsNull", "nullValue()"), ("IsNotNull", "notNullValue()"),
		("Equality", "equalTo(value)"), ("Membership", "oneOf(values)"),
		("InstanceOf", "instanceOf<R>()"), ("SubtypeOf", "subtypeOf<R>()"),
	]),
	("unary.composite", "CompositePredicate", "answers from the answers of its operands", [
		("Conjunction", "and, allOf"), ("Disjunction", "or, anyOf"), ("ExclusiveDisjunction", "xor"),
		("Implication", "implies"), ("Equivalence", "iff"), ("Negation", "!, noneOf"),
	]),
	("unary.decorated", "DecoratedPredicate", "keeps the answer of the one it holds", [
		("NamedPredicate", "by, named"), ("Projection", "on"),
	]),
]


def plate(a, bottom):
	a.parts.insert(0, f'<rect x="16" y="16" width="{a.w - 32}" height="{bottom - 16}" rx="12" fill="{a.p["plate"]}"/>')


def branch(a, x, y, w, directory, name, note, rows):
	"""A sealed branch: a grey block with its classes under the note, each with the call that builds it."""
	h = b.BLOCK + b.CELLS + len(rows) * ROW_H + (len(rows) - 1) * ROW_GAP + 12
	a.rect(x, y, w, h, "card", r=6)
	b.tag(a, x + 12, y + 12, directory, mono=True)
	a.name(x + 12, y + 48, name, mono=True)
	a.t(x + 12, y + b.BLOCK - 12, note)
	cy = y + b.BLOCK + b.CELLS
	for kind, call in rows:
		a.add(f'<rect x="{x + 12:.1f}" y="{cy:.1f}" width="{w - 24:.1f}" height="{ROW_H}" rx="4" '
			f'fill="{a.p["soft"]}" fill-opacity="0.12"/>')
		a.t(x + 20, cy + 20.5, kind, size=b.PART, color="ink", weight="600", mono=True)
		a.t(x + w - 20, cy + 20.5, call, size=b.PART, anchor="end", mono=True)
		cy += ROW_H + ROW_GAP
	return y + h


def hierarchy(pal):
	a = b.Art(1000, 0, pal)
	width = a.w - 2 * EDGE
	column = (width - 2 * b.GAP) / 3
	root, base = EDGE, EDGE + b.BLOCK + b.FRAMES
	branches = base + b.BLOCK + b.FRAMES
	b.block(a, EDGE, root, width, "blue", "predicate.unary", "Predicate<in T>",
		"public fun interface (T) -> Boolean; a lambda implements it directly")
	b.block(a, EDGE, base, width, None, "predicate.unary", "AbstractPredicate",
		"internal root: prints as name predicate [expression], requires equals and hashCode")
	bottom = max(
		branch(a, EDGE + i * (column + b.GAP), branches, column, *spec)
		for i, spec in enumerate(BRANCHES)
	)
	xs = [EDGE + i * (column + b.GAP) + column / 3 for i in range(3)]
	trunk = xs[1]
	b.link(a, trunk, base, root + b.BLOCK, b.BUILDS)
	a.t(trunk + 20, (base + root + b.BLOCK) / 2 + 4, "implements")
	# the three branches meet on one line halfway up and extend the root as one
	bus = branches - b.FRAMES / 2
	for x in xs:
		b.dot(a, x, branches - b.AIR - b.DOT)
	_, head = b.arrowhead(a, trunk, base + b.BLOCK + b.AIR, 0, -1)
	b.line(a, f"M{xs[0]},{branches - b.AIR - b.DOT} L{xs[0]},{bus + b.BEND} Q{xs[0]},{bus} {xs[0] + b.BEND},{bus} "
		f"L{xs[2] - b.BEND},{bus} Q{xs[2]},{bus} {xs[2]},{bus + b.BEND} L{xs[2]},{branches - b.AIR - b.DOT}", b.BUILDS)
	b.line(a, f"M{trunk},{branches - b.AIR - b.DOT} L{trunk},{head}", b.BUILDS)
	a.t(trunk + 20, bus - 8, "extends")
	a.h = bottom + 24 + 16
	plate(a, bottom + 24)
	return a


# ---------------------------------------------------------------------- simplify
# The tree of a predicate as written and as simplify gives it back. A connective is what one types, a
# leaf a named predicate in a chip; what simplify drops is pale, the rule that drops it stands on its row
INDENT, PITCH, TOP = 28, 32, 76
MONO_W = 7.8  # a mono char at 13

BEFORE = [
	(0, "and", False, None),
	(1, "isVerified", False, None),
	(1, "or", True, None),
	(2, "isActive", False, None),
	(2, "never", True, "a or never is a"),
	(1, "or", True, None),
	(2, "hasMoney", False, None),
	(2, "and", True, "a or (a and b) is a"),
	(3, "hasMoney", True, None),
	(3, "isActive", True, None),
]
AFTER = [
	(0, "and", False, None),
	(1, "isVerified", False, None),
	(1, "isActive", False, None),
	(1, "hasMoney", False, None),
]
CONNECTIVES = ("and", "or")


def baseline(i):
	return TOP + i * PITCH + 20


def tree(a, x0, rows):
	stack = []
	for i, (depth, text, pale, _) in enumerate(rows):
		del stack[depth:]
		x, y = x0 + depth * INDENT, baseline(i)
		if stack:
			parent = stack[-1]
			px = x0 + rows[parent][0] * INDENT + 6
			color = "slot" if pale else "line"
			a.path(f"M{px},{baseline(parent) + 8} L{px},{y - 9} Q{px},{y - 5} {px + 4},{y - 5} L{x - 6},{y - 5}", color)
		stack.append(i)
		if text in CONNECTIVES:
			a.t(x, y + 1, text, size=b.CODE, color="mute" if pale else "ink", weight="600", mono=True)
		else:
			a.rect(x - 4, y - 15, len(text) * MONO_W + 16, 22, "ghost" if pale else "card", r=4)
			a.t(x + 4, y + 1, text, size=b.CODE, color="mute" if pale else "ink", weight="600", mono=True)


def simplify(pal):
	a = b.Art(640, 0, pal)
	notes, after = 252, 480
	a.t(EDGE, TOP - 16, "as written", color="mute")
	a.t(after, TOP - 16, "after simplify()", color="mute")
	tree(a, EDGE, BEFORE)
	tree(a, after, AFTER)
	for i, (_, _, _, rule) in enumerate(BEFORE):
		if rule:
			a.t(notes, baseline(i), rule, mono=True)
	a.harrow(notes, baseline(0) - 5, after - 24)
	bottom = baseline(len(BEFORE) - 1) + 24
	a.h = bottom + 24 + 16
	plate(a, bottom + 24)
	return a


DIAGRAMS = {"predicate-hierarchy": hierarchy, "predicate-simplify": simplify}

if __name__ == "__main__":
	for name, draw in DIAGRAMS.items():
		for theme, pal in b.PALETTE.items():
			(b.OUT / f"{name}-{theme}.svg").write_text(draw(pal).svg())
