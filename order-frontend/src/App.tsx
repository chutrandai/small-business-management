import { Navbar, Container, Tabs, Tab } from 'react-bootstrap';
import { useState } from 'react';
import CustomerManagement from './components/CustomerManagement';
import OrderManagement from './components/OrderManagement';
import './App.css';

function App() {
  const [key, setKey] = useState('orders');

  return (
    <>
      <Navbar bg="dark" variant="dark" expand="lg" className="shadow-sm">
        <Container>
          <Navbar.Brand href="#home" className="fw-bold fs-3 text-uppercase tracking-wider">
            <span className="text-primary">Small</span> Management
          </Navbar.Brand>
        </Container>
      </Navbar>

      <main className="py-2">
        <Container>
          <Tabs
            id="management-tabs"
            activeKey={key}
            onSelect={(k) => setKey(k || 'orders')}
            className="mt-3"
          >
            <Tab eventKey="orders" title="Đơn hàng">
              <div className="pt-3">
                <OrderManagement />
              </div>
            </Tab>
            <Tab eventKey="customers" title="Khách hàng">
              <div className="pt-3">
                <CustomerManagement />
              </div>
            </Tab>
          </Tabs>
        </Container>
      </main>

      <footer className="mt-5 py-4 border-top text-center text-muted small">
        &copy; 2026 Small Order Management. Powered by AntiGravity.
      </footer>
    </>
  );
}

export default App;
