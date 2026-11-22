using CommunityToolkit.Mvvm.Input;
using medviser_v1.Models;

namespace medviser_v1.PageModels
{
    public interface IProjectTaskPageModel
    {
        IAsyncRelayCommand<ProjectTask> NavigateToTaskCommand { get; }
        bool IsBusy { get; }
    }
}