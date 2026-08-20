<?php

class PromotedExample
{
    public function __construct(
        public int|string $id,
        protected ?string $note = null,
        private $plain = 'default'
    ) {
        echo "body:", $this->id, ":", $this->note, ":", $this->plain, "\n";
    }

    public function snapshot(): string
    {
        return $this->id . ':' . $this->note . ':' . $this->plain;
    }
}

class SilentPromoted
{
    public function __construct(public string $value)
    {
    }
}

$value = new PromotedExample(note: 'named', id: 42);
echo $value->snapshot(), "\n";

$silent = new SilentPromoted(value: 'initialized');
echo $silent->value, "\n";

$properties = (new ReflectionClass(PromotedExample::class))->getProperties();
foreach ($properties as $property) {
    echo $property->getName(), ':', $property->isPromoted() ? 'promoted' : 'plain', ':', (string) $property->getType(), "\n";
}

$parameters = (new ReflectionMethod(PromotedExample::class, '__construct'))->getParameters();
foreach ($parameters as $parameter) {
    echo $parameter->getName(), ':', $parameter->isPromoted() ? 'promoted' : 'plain', "\n";
}
