# not, or, comparison with % and unary minus
# expect ast: (if (or (not (== (% 10 3) 1)) (< (neg 1) 0)) 1 0)
# expect check: OK
# expect static: 1
# expect dynamic: 1
if not (10 % 3 == 1) or -1 < 0 then 1 else 0
