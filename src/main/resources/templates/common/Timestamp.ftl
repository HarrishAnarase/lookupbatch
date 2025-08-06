<#ftl output_format="XML">
<#setting number_format="computer">

<#assign now = _utils.getLocalDateTime()>

<Timestamp>
    <Year>${now.getYear()}</Year>
    <Month>${now.getMonth().getValue()}</Month>
    <Day>${now.getDayOfMonth()}</Day>
    <Hour>${now.getHour()}</Hour>
    <Minute>${now.getMinute()}</Minute>
    <Second>${now.getSecond()}</Second>
</Timestamp>
