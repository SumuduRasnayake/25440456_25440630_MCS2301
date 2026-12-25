# Type error: a boolean argument to a function (all functions are int -> int)
# expect ast: (fun inc x (+ x 1) (call inc true))
# expect check: TYPE ERROR
let fun inc(x) = x + 1 in inc(true)
