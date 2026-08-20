<?php

function join_values(string $left, string $right): string
{
    return $left . ':' . $right;
}

class CallableExample
{
    public function prefix(string $value): string
    {
        return 'object:' . $value;
    }

    public static function twice(int $value): int
    {
        return $value * 2;
    }

    private function hidden(): string
    {
        return 'hidden';
    }
}

$function = join_values(...);
$object = new CallableExample();
$method = $object->prefix(...);
$static = CallableExample::twice(...);
$name = 'join_values';
$dynamic = $name(...);

echo $function instanceof Closure ? 'closure' : 'other', ':', $function('a', 'b'), "\n";
echo $method('value'), "\n";
echo $static(6), "\n";
echo $dynamic('x', 'y'), "\n";

try {
    $invalid = $object->hidden(...);
} catch (Error $error) {
    echo get_class($error), ":access\n";
}

try {
    $missing = missing_callable(...);
} catch (Error $error) {
    echo get_class($error), ":missing\n";
}
