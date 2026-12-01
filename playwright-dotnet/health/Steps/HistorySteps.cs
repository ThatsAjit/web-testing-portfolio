using CuraTests.Support;
using NUnit.Framework;
using Reqnroll;

namespace CuraTests.Steps;

[Binding]
public sealed class HistorySteps
{
    private readonly ScenarioState _state;

    public HistorySteps(ScenarioState state)
    {
        _state = state;
    }

    [Then("the history is empty")]
    public async Task ThenTheHistoryIsEmpty()
    {
        var history = _state.RequireHistory();
        Assert.That(await history.IsEmptyAsync(), Is.True, "History shows no appointment");
        Assert.That(await history.CountAsync(), Is.Zero, "History panels");
    }

    [Then("the history has {int} appointments")]
    public async Task ThenTheHistoryHasAppointments(int count)
    {
        Assert.That(await _state.RequireHistory().CountAsync(), Is.EqualTo(count), "History panels");
    }

    [Then("history entry {int} shows:")]
    public async Task ThenHistoryEntryShows(int index, DataTable table)
    {
        var entry = (await _state.RequireHistory().AppointmentsAsync())[index - 1];
        foreach (var (key, value) in AppointmentSteps.KeyValues(table))
        {
            Assert.That(entry[key], Is.EqualTo(value ?? ""), key);
        }
    }
}
