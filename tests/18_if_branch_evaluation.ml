# Verify that the unselected branch is not evaluated.
# The else branch contains division by zero.
# expect ast: (if true (% (neg 7) 3) (/ 1 0))
# expect check: OK
# expect static: -1
# expect dynamic: -1

if true then -7 % 3 else 1 / 0
