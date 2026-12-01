using Microsoft.UI.Xaml;
using Microsoft.UI.Xaml.Data;

namespace ArenaAIAgent.Windows.Views.Converters;

public sealed class NegatedBoolConverter : IValueConverter
{
    public object Convert(object value, Type targetType, object parameter, string language)
        => value is bool b ? !b : true;

    public object ConvertBack(object value, Type targetType, object parameter, string language)
        => value is bool b ? !b : false;
}