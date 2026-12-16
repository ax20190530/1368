import onElHidden from './onElHidden';
import onElDrop from './onMapDrop';
import onTableDrop from './onTableDrop';

export default function createDirective(app) {
    app.directive('elHidden', onElHidden);
    app.directive('onElDrop', onElDrop);
    app.directive('onTableDrop', onTableDrop);
}

