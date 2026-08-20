<?php

#[Attribute]
class Marker
{
    public string $label;
    public int $level;

    public function __construct(string $label, int $level = 1)
    {
        $this->label = $label;
        $this->level = $level;
    }
}

#[Marker(level: 2, label: 'class')]
class Tagged
{
    #[Marker('property')]
    public string $value = 'ready';

    #[Marker('method')]
    public function run(#[Marker('parameter')] string $input): string
    {
        return $input;
    }
}

#[Attribute(255)]
class RepeatableMarker
{
    public string $label;

    public function __construct(string $label)
    {
        $this->label = $label;
    }
}

#[RepeatableMarker('first')]
#[RepeatableMarker('second')]
class RepeatedTagged
{
}

#[Attribute(4)]
class MethodOnly
{
}

#[MethodOnly]
class InvalidTarget
{
}

#[Marker('function')]
function tagged_function(): void
{
}

function show_attribute(ReflectionAttribute $attribute): void
{
    $arguments = $attribute->getArguments();
    echo $attribute->getName(), ':', $attribute->getTarget(), ':',
        isset($arguments['label']) ? $arguments['label'] : $arguments[0], ':',
        isset($arguments['level']) ? $arguments['level'] : '-', ':',
        $attribute->isRepeated() ? 'repeat' : 'single', "\n";
    $instance = $attribute->newInstance();
    echo 'instance:', $instance->label, ':', $instance->level, "\n";
}

$class = new ReflectionClass(Tagged::class);
show_attribute($class->getAttributes(Marker::class)[0]);
show_attribute($class->getProperty('value')->getAttributes()[0]);
show_attribute($class->getMethod('run')->getAttributes()[0]);
show_attribute($class->getMethod('run')->getParameters()[0]->getAttributes()[0]);
show_attribute((new ReflectionFunction('tagged_function'))->getAttributes()[0]);

$repeated = (new ReflectionClass(RepeatedTagged::class))->getAttributes();
echo count($repeated), ':', $repeated[0]->isRepeated() ? 'repeat' : 'single', ':',
    $repeated[1]->newInstance()->label, "\n";

try {
    (new ReflectionClass(InvalidTarget::class))->getAttributes()[0]->newInstance();
} catch (Error $error) {
    echo "target-error\n";
}
