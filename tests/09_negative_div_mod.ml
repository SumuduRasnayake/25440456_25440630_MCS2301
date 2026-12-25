# / and % round toward zero, so % takes the sign of the left operand
# expect ast: (let a (neg 7) (+ (* (% a 2) 10) (/ a 2)))
# expect check: OK
# expect static: -13
# expect dynamic: -13
let a = -7 in a % 2 * 10 + a / 2
