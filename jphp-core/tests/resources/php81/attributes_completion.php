--TEST--
PHP attributes on every declaration target and array/class-constant arguments.
--FILE--
<?php

class Labels {
    const PRIMARY = 'primary';
}

#[Attribute(Attribute::TARGET_ALL | Attribute::IS_REPEATABLE)]
class Meta {
    public array $data;
    public string $label;

    public function __construct(array $data, string $label) {
        $this->data = $data;
        $this->label = $label;
    }
}

#[Meta([1, 2, ['nested' => 3]], Labels::PRIMARY)]
class Marked {
    #[Meta([], Labels::PRIMARY)]
    public string $property;

    #[Meta([4], Labels::PRIMARY)]
    const VALUE = 42;

    #[Meta([], Labels::PRIMARY)]
    public function method(#[Meta([], Labels::PRIMARY)] string $parameter) {
    }
}

#[Meta([], Labels::PRIMARY)]
function markedFunction() {
}

$classAttribute = (new ReflectionClass(Marked::class))->getAttributes()[0];
$arguments = $classAttribute->getArguments();
echo count($arguments[0]), ':', $arguments[0][2]['nested'], ':', $arguments[1], "\n";

$constantAttribute = (new ReflectionClassConstant(Marked::class, 'VALUE'))->getAttributes()[0];
$instance = $constantAttribute->newInstance();
echo $constantAttribute->getTarget(), ':', $instance->label, ':', $instance->data[0], "\n";

echo count((new ReflectionFunction('markedFunction'))->getAttributes()), "\n";
echo count((new ReflectionMethod(Marked::class, 'method'))->getAttributes()), "\n";
echo count((new ReflectionProperty(Marked::class, 'property'))->getAttributes()), "\n";
echo count((new ReflectionParameter([Marked::class, 'method'], 0))->getAttributes()), "\n";

?>
--EXPECT--
3:3:primary
16:primary:4
1
1
1
1
